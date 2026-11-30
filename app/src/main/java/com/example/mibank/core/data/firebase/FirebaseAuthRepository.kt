package com.example.mibank.core.data.firebase

import com.example.mibank.core.data.AuthRepository
import com.example.mibank.core.model.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

/**
 * Autenticación con Firebase Auth + perfil del usuario en Firestore.
 *
 * La app entra con celular + PIN, pero Firebase Auth pide correo + contraseña (mínimo 6 caracteres).
 * Por eso: correo = "<celular>@mibank.app" y contraseña = PIN + sufijo fijo.
 * Firebase es quien valida si el PIN es correcto; no hay que leer la base antes de iniciar sesión.
 */
object FirebaseAuthRepository : AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private const val INITIAL_BALANCE = 1284500L // mismo saldo inicial que FakeRepository

    private val _currentUser = MutableStateFlow<User?>(null)

    init {
        // Cada vez que cambia la sesión (abrir app, login, logout) se actualiza el usuario actual
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid == null) {
                _currentUser.value = null
            } else {
                loadProfile(uid)
            }
        }
    }

    private fun loadProfile(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    _currentUser.value = User(
                        id = uid,
                        name = doc.getString("name") ?: "",
                        phone = doc.getString("phone") ?: ""
                    )
                }
            }
    }

    private fun emailFor(phone: String) = "$phone@mibank.app"

    private fun passwordFor(pin: String) = pin + "mibank123"

    // Huella SHA-256 del PIN, para que el PIN nunca quede en texto plano en Firestore
    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Convierte los errores de Firebase en mensajes en español para la pantalla
    private fun translateError(e: Exception): String = when (e) {
        is FirebaseAuthUserCollisionException -> "El número de celular ya está registrado."
        is FirebaseAuthInvalidUserException -> "El número de celular no está registrado."
        is FirebaseAuthInvalidCredentialsException -> "Teléfono o PIN incorrectos."
        is FirebaseNetworkException -> "Sin conexión a internet. Verifica tu red."
        else -> e.message ?: "Ocurrió un error inesperado."
    }

    override suspend fun login(phone: String, pin: String): Result<User> {
        return try {
            // 1. Firebase Auth valida celular + PIN
            val result = auth.signInWithEmailAndPassword(emailFor(phone), passwordFor(pin)).await()
            val uid = result.user?.uid ?: throw Exception("No se pudo iniciar sesión.")

            // 2. Ya autenticados, leemos el perfil
            val doc = db.collection("users").document(uid).get().await()
            val user = User(id = uid, name = doc.getString("name") ?: "", phone = phone)
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(translateError(e)))
        }
    }

    override suspend fun register(name: String, phone: String, pin: String): Result<User> {
        return try {
            // 1. Crear la cuenta en Firebase Auth (si el celular ya existe, Firebase lanza UserCollision)
            val result = auth.createUserWithEmailAndPassword(emailFor(phone), passwordFor(pin)).await()
            val firebaseUser = result.user ?: throw Exception("Error al crear la cuenta.")

            // 2. Guardar el perfil en Firestore: users/{uid}
            val userMap = mapOf(
                "name" to name,
                "email" to emailFor(phone),
                "phone" to phone,
                "pinHash" to sha256(pin),
                "balance" to INITIAL_BALANCE,
                "createdAt" to FieldValue.serverTimestamp()
            )
            try {
                db.collection("users").document(firebaseUser.uid).set(userMap).await()
            } catch (e: Exception) {
                // Si falla Firestore, borramos la cuenta de Auth para no dejarla a medias
                firebaseUser.delete().await()
                throw e
            }

            val user = User(id = firebaseUser.uid, name = name, phone = phone)
            _currentUser.value = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception(translateError(e)))
        }
    }

    override fun currentUser(): StateFlow<User?> = _currentUser.asStateFlow()

    override fun logout() {
        auth.signOut() // el AuthStateListener pone currentUser en null
    }
}
