package com.mindmatrix.gramakhata.data

data class CustomerBalance(
    val customerId: Long,
    val name: String,
    val phone: String,
    val photoUri: String?,
    val totalCreditPaise: Long,
    val totalPaymentPaise: Long,
    val balancePaise: Long
)
