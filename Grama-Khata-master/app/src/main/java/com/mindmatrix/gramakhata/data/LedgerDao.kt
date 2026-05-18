package com.mindmatrix.gramakhata.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Insert
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Query(
        """
        SELECT
            c.id AS customerId,
            c.name AS name,
            c.phone AS phone,
            c.photoUri AS photoUri,
            COALESCE(SUM(CASE WHEN t.type = 'CREDIT' THEN t.amountPaise ELSE 0 END), 0) AS totalCreditPaise,
            COALESCE(SUM(CASE WHEN t.type = 'PAYMENT' THEN t.amountPaise ELSE 0 END), 0) AS totalPaymentPaise,
            COALESCE(SUM(CASE
                WHEN t.type = 'CREDIT' THEN t.amountPaise
                WHEN t.type = 'PAYMENT' THEN -t.amountPaise
                ELSE 0
            END), 0) AS balancePaise
        FROM customers c
        LEFT JOIN transactions t ON t.customerId = c.id
        GROUP BY c.id
        ORDER BY balancePaise DESC, c.name COLLATE NOCASE ASC
        """
    )
    fun observeCustomerBalances(): Flow<List<CustomerBalance>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun observeCustomer(customerId: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun observeTransactions(customerId: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT
            t.id AS id,
            t.customerId AS customerId,
            c.name AS customerName,
            t.amountPaise AS amountPaise,
            t.type AS type,
            t.note AS note,
            t.createdAt AS createdAt
        FROM transactions t
        INNER JOIN customers c ON c.id = t.customerId
        WHERE t.createdAt BETWEEN :startInclusive AND :endInclusive
        ORDER BY t.createdAt DESC
        """
    )
    suspend fun transactionsBetween(startInclusive: Long, endInclusive: Long): List<TransactionWithCustomer>

    @Query(
        """
        SELECT
            t.id AS id,
            t.customerId AS customerId,
            c.name AS customerName,
            t.amountPaise AS amountPaise,
            t.type AS type,
            t.note AS note,
            t.createdAt AS createdAt
        FROM transactions t
        INNER JOIN customers c ON c.id = t.customerId
        WHERE t.customerId = :customerId AND t.createdAt BETWEEN :startInclusive AND :endInclusive
        ORDER BY t.createdAt DESC
        """
    )
    suspend fun transactionsForCustomerBetween(
        customerId: Long,
        startInclusive: Long,
        endInclusive: Long
    ): List<TransactionWithCustomer>

    @Query(
        """
        SELECT
            c.id AS customerId,
            c.name AS name,
            c.phone AS phone,
            c.photoUri AS photoUri,
            COALESCE(SUM(CASE WHEN t.type = 'CREDIT' THEN t.amountPaise ELSE 0 END), 0) AS totalCreditPaise,
            COALESCE(SUM(CASE WHEN t.type = 'PAYMENT' THEN t.amountPaise ELSE 0 END), 0) AS totalPaymentPaise,
            COALESCE(SUM(CASE
                WHEN t.type = 'CREDIT' THEN t.amountPaise
                WHEN t.type = 'PAYMENT' THEN -t.amountPaise
                ELSE 0
            END), 0) AS balancePaise
        FROM customers c
        LEFT JOIN transactions t ON t.customerId = c.id
        GROUP BY c.id
        ORDER BY balancePaise DESC, c.name COLLATE NOCASE ASC
        """
    )
    suspend fun customerBalancesNow(): List<CustomerBalance>
}
