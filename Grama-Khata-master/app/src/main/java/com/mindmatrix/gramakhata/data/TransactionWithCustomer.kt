package com.mindmatrix.gramakhata.data

data class TransactionWithCustomer(
    val id: Long,
    val customerId: Long,
    val customerName: String,
    val amountPaise: Long,
    val type: String,
    val note: String,
    val createdAt: Long
)
