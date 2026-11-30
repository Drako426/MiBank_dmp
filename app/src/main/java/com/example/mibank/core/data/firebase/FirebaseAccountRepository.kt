package com.example.mibank.core.data.firebase

import com.example.mibank.core.data.AccountRepository
import com.example.mibank.core.model.Transaction
import com.example.mibank.core.model.TxType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

/**
 * Saldo, historial y transferencias usando Cloud Firestore.
 *
 * Estructura:
 *  users/{uid}                       -> name, phone, pinHash, balance...
 *  users/{uid}/transactions/{txId}   -> movimientos de ese usuario
 */
object FirebaseAccountRepository : AccountRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _balance = MutableStateFlow(0L)
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())

    // Escuchas activas de Firestore, para poder cancelarlas al cambiar de usuario
    private var balanceListener: ListenerRegistration? = null
    private var txListener: ListenerRegistration? = null
    private var listeningUid: String? = null

    init {
        // Si alguien cierra sesión y entra otra cuenta, cambiamos a los datos del nuevo usuario
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid != listeningUid) {
                stopListening()
                if (uid != null) startListening(uid)
            }
        }
    }

    private fun stopListening() {
        balanceListener?.remove()
        txListener?.remove()
        balanceListener = null
        txListener = null
        listeningUid = null
        _balance.value = 0L
        _transactions.value = emptyList()
    }

    private fun startListening(uid: String) {
        listeningUid = uid
        val userRef = db.collection("users").document(uid)

        // Saldo en tiempo real
        balanceListener = userRef.addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                _balance.value = doc.getLong("balance") ?: 0L
            }
        }

        // Historial en tiempo real, del más reciente al más antiguo
        txListener = userRef.collection("transactions")
            .orderBy("dateMillis", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _transactions.value = snapshot.documents.map { it.toTransaction() }
                }
            }
    }

    // Convierte un documento de Firestore en nuestro data class Transaction
    private fun DocumentSnapshot.toTransaction(): Transaction {
        val type = try {
            TxType.valueOf(getString("type") ?: "SENT")
        } catch (_: Exception) {
            TxType.SENT
        }
        return Transaction(
            id = getString("id") ?: id,
            type = type,
            amount = getLong("amount") ?: 0L,
            counterpartName = getString("counterpartName") ?: "",
            counterpartPhone = getString("counterpartPhone") ?: "",
            dateMillis = getLong("dateMillis") ?: 0L,
            note = getString("note")
        )
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    override fun balance(): StateFlow<Long> = _balance.asStateFlow()

    override fun transactions(): StateFlow<List<Transaction>> = _transactions.asStateFlow()

    override suspend fun send(toPhone: String, amount: Long, pin: String, note: String?): Result<Transaction> {
        val uid = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado."))

        return try {
            if (amount <= 0) throw Exception("El monto debe ser mayor a cero.")

            // 1. Datos del que envía y validación del PIN
            val senderRef = db.collection("users").document(uid)
            val senderDoc = senderRef.get().await()
            if (!senderDoc.exists()) throw Exception("Usuario remitente no encontrado.")

            if (sha256(pin) != senderDoc.getString("pinHash")) throw Exception("PIN incorrecto.")

            val senderName = senderDoc.getString("name") ?: ""
            val senderPhone = senderDoc.getString("phone") ?: ""
            if (toPhone == senderPhone) throw Exception("No puedes transferir a tu propio número.")

            // 2. Buscar al destinatario por su celular
            val recipientQuery = db.collection("users").whereEqualTo("phone", toPhone).get().await()
            val recipientDoc = recipientQuery.documents.firstOrNull()
                ?: throw Exception("El número de celular del destinatario no existe.")
            val recipientRef = recipientDoc.reference
            val recipientName = recipientDoc.getString("name") ?: ""

            val txId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()

            // 3. Transacción atómica: o se hace todo, o no se hace nada
            db.runTransaction { transaction ->
                val senderBal = transaction.get(senderRef).getLong("balance") ?: 0L
                val recipientBal = transaction.get(recipientRef).getLong("balance") ?: 0L

                if (senderBal < amount) throw Exception("Saldo insuficiente.")

                transaction.update(senderRef, "balance", senderBal - amount)
                transaction.update(recipientRef, "balance", recipientBal + amount)

                // Movimiento de salida para quien envía
                transaction.set(
                    senderRef.collection("transactions").document(txId),
                    mapOf(
                        "id" to txId, "type" to TxType.SENT.name, "amount" to amount,
                        "counterpartName" to recipientName, "counterpartPhone" to toPhone,
                        "dateMillis" to now, "note" to note
                    )
                )
                // Movimiento de entrada para quien recibe
                transaction.set(
                    recipientRef.collection("transactions").document(txId),
                    mapOf(
                        "id" to txId, "type" to TxType.RECEIVED.name, "amount" to amount,
                        "counterpartName" to senderName, "counterpartPhone" to senderPhone,
                        "dateMillis" to now, "note" to note
                    )
                )
            }.await()

            Result.success(
                Transaction(
                    id = txId, type = TxType.SENT, amount = amount,
                    counterpartName = recipientName, counterpartPhone = toPhone,
                    dateMillis = now, note = note
                )
            )
        } catch (e: Exception) {
            // Firestore envuelve el error de la transacción; buscamos el mensaje original
            val message = e.cause?.message ?: e.message
            Result.failure(Exception(message ?: "Error al realizar la transferencia."))
        }
    }
}
