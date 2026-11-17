package com.example.mibank.core.data

import com.example.mibank.core.model.Contact

interface ContactRepository {
    fun frequentContacts(): List<Contact>
}
