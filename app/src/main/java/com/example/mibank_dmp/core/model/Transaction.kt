package com.example.mibank_dmp.core.model

enum class TxType {
    SENT,
    RECEIVED,
    PAYMENT,
    POCKET
}

data class Transaction(
    val id: String,
    val type: TxType,
    val amount: Long,
    val counterpartName: String,
    val counterpartPhone: String,
    val dateMillis: Long,
    val note: String? = null
)
