package com.example.mibank.core.data

import com.example.mibank.core.model.Contact
import com.example.mibank.core.model.Transaction
import com.example.mibank.core.model.TxType
import com.example.mibank.core.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object FakeRepository : AuthRepository, AccountRepository, ContactRepository {

    private val defaultUser = User(
        id = "usr_001",
        name = "Andrés Gómez",
        phone = "3104567821"
    )

    private val _currentUser = MutableStateFlow<User?>(defaultUser)
    private val _balance = MutableStateFlow(1284500L)
    private val _transactions = MutableStateFlow(
        listOf(
            Transaction(
                id = "tx_001",
                type = TxType.RECEIVED,
                amount = 250000L,
                counterpartName = "María Rodríguez",
                counterpartPhone = "3001234567",
                dateMillis = System.currentTimeMillis() - 86400000L,
                note = "Pago de cena"
            ),
            Transaction(
                id = "tx_002",
                type = TxType.SENT,
                amount = 50000L,
                counterpartName = "Carlos Pérez",
                counterpartPhone = "3209876543",
                dateMillis = System.currentTimeMillis() - 172800000L,
                note = "Almuerzo"
            ),
            Transaction(
                id = "tx_003",
                type = TxType.PAYMENT,
                amount = 120000L,
                counterpartName = "Tienda Éxito",
                counterpartPhone = "3000000000",
                dateMillis = System.currentTimeMillis() - 259200000L,
                note = "Mercado"
            ),
            Transaction(
                id = "tx_004",
                type = TxType.POCKET,
                amount = 100000L,
                counterpartName = "Bolsillo Ahorro",
                counterpartPhone = "0000000000",
                dateMillis = System.currentTimeMillis() - 345600000L,
                note = "Ahorro mensual"
            )
        )
    )

    private val _contacts = listOf(
        Contact(name = "María Rodríguez", phone = "3001234567"),
        Contact(name = "Carlos Pérez", phone = "3209876543"),
        Contact(name = "Laura Martínez", phone = "3158889900")
    )

    // AuthRepository
    override suspend fun login(phone: String, pin: String): Result<User> {
        return if (phone == defaultUser.phone && pin == "1234") {
            _currentUser.value = defaultUser
            Result.success(defaultUser)
        } else {
            Result.failure(IllegalArgumentException("Teléfono o PIN incorrectos"))
        }
    }

    override suspend fun register(name: String, phone: String, pin: String): Result<User> {
        val newUser = User(
            id = UUID.randomUUID().toString(),
            name = name,
            phone = phone
        )
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    override fun currentUser(): StateFlow<User?> = _currentUser.asStateFlow()

    override fun logout() {
        _currentUser.value = null
    }

    // AccountRepository
    override fun balance(): StateFlow<Long> = _balance.asStateFlow()

    override fun transactions(): StateFlow<List<Transaction>> = _transactions.asStateFlow()

    override suspend fun send(toPhone: String, amount: Long, pin: String, note: String?): Result<Transaction> {
        if (pin != "1234") {
            return Result.failure(IllegalArgumentException("PIN incorrecto"))
        }
        if (amount <= 0 || amount > _balance.value) {
            return Result.failure(IllegalArgumentException("Saldo insuficiente"))
        }

        val newTx = Transaction(
            id = UUID.randomUUID().toString(),
            type = TxType.SENT,
            amount = amount,
            counterpartName = "Contacto ($toPhone)",
            counterpartPhone = toPhone,
            dateMillis = System.currentTimeMillis(),
            note = note
        )

        _balance.value -= amount
        _transactions.value = listOf(newTx) + _transactions.value
        return Result.success(newTx)
    }

    // ContactRepository
    override suspend fun frequentContacts(): List<Contact> = _contacts
}
