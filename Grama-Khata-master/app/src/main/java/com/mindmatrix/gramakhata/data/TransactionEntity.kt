package com.mindmatrix.gramakhata.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

const val TRANSACTION_CREDIT = "CREDIT"
const val TRANSACTION_PAYMENT = "PAYMENT"

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("customerId"),
        Index("createdAt")
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val amountPaise: Long,
    val type: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
