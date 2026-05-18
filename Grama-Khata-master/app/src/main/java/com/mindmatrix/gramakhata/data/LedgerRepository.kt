package com.mindmatrix.gramakhata.data

import com.mindmatrix.gramakhata.util.formatRupees
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LedgerRepository(private val dao: LedgerDao) {
    val customerBalances = dao.observeCustomerBalances()

    fun observeCustomer(customerId: Long) = dao.observeCustomer(customerId)

    fun observeTransactions(customerId: Long) = dao.observeTransactions(customerId)

    suspend fun addCustomer(name: String, phone: String, photoUri: String?): Long {
        return dao.insertCustomer(
            CustomerEntity(
                name = name.trim(),
                phone = phone.trim(),
                photoUri = photoUri
            )
        )
    }

    suspend fun updateCustomer(customer: CustomerEntity, name: String, phone: String, photoUri: String?) {
        dao.updateCustomer(
            customer.copy(
                name = name.trim(),
                phone = phone.trim(),
                photoUri = photoUri
            )
        )
    }

    suspend fun deleteCustomer(customer: CustomerEntity) {
        dao.deleteCustomer(customer)
    }

    suspend fun recordCredit(customerId: Long, amountPaise: Long, note: String) {
        recordTransaction(customerId, amountPaise, TRANSACTION_CREDIT, note)
    }

    suspend fun recordPayment(customerId: Long, amountPaise: Long, note: String) {
        recordTransaction(customerId, amountPaise, TRANSACTION_PAYMENT, note)
    }

    suspend fun buildDailyReport(): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val end = calendar.timeInMillis

        val transactions = dao.transactionsBetween(start, end)
        val balances = dao.customerBalancesNow()
        val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(start)
        val totalCredit = transactions.filter { it.type == TRANSACTION_CREDIT }.sumOf { it.amountPaise }
        val totalPayment = transactions.filter { it.type == TRANSACTION_PAYMENT }.sumOf { it.amountPaise }
        val totalBalance = balances.sumOf { it.balancePaise }

        return buildString {
            appendLine("Grama-Khata Daily Report")
            appendLine(date)
            appendLine()
            appendLine("Given: ${totalCredit.formatRupees()}")
            appendLine("Collected: ${totalPayment.formatRupees()}")
            appendLine("Outstanding: ${totalBalance.formatRupees()}")
            appendLine()
            if (transactions.isEmpty()) {
                appendLine("No transactions recorded today.")
            } else {
                transactions.forEach { transaction ->
                    val label = if (transaction.type == TRANSACTION_CREDIT) "Given" else "Collected"
                    appendLine("$label ${transaction.amountPaise.formatRupees()} - ${transaction.customerName}")
                }
            }
        }
    }

    suspend fun buildCustomerReport(customerId: Long, start: Long, end: Long): String? {
        val customer = dao.observeCustomer(customerId).firstOrNull() ?: return null
        val transactions = dao.transactionsForCustomerBetween(customerId, start, end)
        val startDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(start)
        val endDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(end)

        return buildString {
            appendLine("Grama-Khata Customer Report")
            appendLine("Customer: ${customer.name}")
            appendLine("Period: $startDate to $endDate")
            appendLine()
            if (transactions.isEmpty()) {
                appendLine("No transactions found for this period.")
            } else {
                var totalCredit = 0L
                var totalPayment = 0L
                transactions.forEach { t ->
                    val date = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(t.createdAt)
                    val label = if (t.type == TRANSACTION_CREDIT) {
                        totalCredit += t.amountPaise
                        "Given"
                    } else {
                        totalPayment += t.amountPaise
                        "Collected"
                    }
                    appendLine("$date | $label: ${t.amountPaise.formatRupees()} | ${t.note}")
                }
                appendLine()
                appendLine("Total Given: ${totalCredit.formatRupees()}")
                appendLine("Total Collected: ${totalPayment.formatRupees()}")
                appendLine("Net Balance: ${(totalCredit - totalPayment).formatRupees()}")
            }
        }
    }

    private suspend fun recordTransaction(customerId: Long, amountPaise: Long, type: String, note: String) {
        if (amountPaise <= 0) return
        dao.insertTransaction(
            TransactionEntity(
                customerId = customerId,
                amountPaise = amountPaise,
                type = type,
                note = note.trim()
            )
        )
    }
}
