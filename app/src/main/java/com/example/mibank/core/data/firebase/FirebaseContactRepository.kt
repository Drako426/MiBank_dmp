package com.example.mibank.core.data.firebase

import com.example.mibank.core.model.Contact
import com.example.mibank.core.model.TxType
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Contactos frecuentes obtenidos desde las transacciones anteriores del usuario en Firestore.
 */
object FirebaseContactRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun frequentContacts(): List<Contact> {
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
                .distinctBy { it.phone }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
