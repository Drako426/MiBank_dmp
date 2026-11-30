package com.example.mibank.core.data.firebase

import com.example.mibank.core.data.ContactRepository
import com.example.mibank.core.model.Contact
import com.example.mibank.core.model.TxType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Contactos frecuentes = personas con las que el usuario ya se ha enviado o recibido plata.
 * Se sacan del propio historial (users/{uid}/transactions), así no hay que leer los datos de otros usuarios.
 */
object FirebaseContactRepository : ContactRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override suspend fun frequentContacts(): List<Contact> {
        val uid = auth.currentUser?.uid ?: return emptyList()

        return try {
            val snapshot = db.collection("users").document(uid).collection("transactions")
                .orderBy("dateMillis", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()

            snapshot.documents
                .filter { it.getString("type") == TxType.SENT.name || it.getString("type") == TxType.RECEIVED.name }
                .map { doc ->
                    Contact(
                        name = doc.getString("counterpartName") ?: "Usuario",
                        phone = doc.getString("counterpartPhone") ?: ""
                    )
                }
                .filter { it.phone.isNotBlank() }
                .distinctBy { it.phone } // un contacto por número, el más reciente primero
        } catch (_: Exception) {
            emptyList()
        }
    }
}
