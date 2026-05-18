package com.mindmatrix.gramakhata.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramakhata.data.CustomerBalance
import com.mindmatrix.gramakhata.data.CustomerEntity
import com.mindmatrix.gramakhata.data.TRANSACTION_CREDIT
import com.mindmatrix.gramakhata.data.TransactionEntity
import com.mindmatrix.gramakhata.util.formatRupees
import com.mindmatrix.gramakhata.util.rememberImageBitmap
import com.mindmatrix.gramakhata.util.sendSmsReminder
import com.mindmatrix.gramakhata.util.sendWhatsAppReminder
import com.mindmatrix.gramakhata.util.shareText
import com.mindmatrix.gramakhata.util.toPaiseOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class TransactionMode { Give, Take }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GramaKhataApp(viewModel: GramaKhataViewModel) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()

    if (!isAuthenticated) {
        LoginScreen(onAuthenticate = viewModel::authenticate)
        return
    }

    val customers by viewModel.customerBalances.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val transactions by viewModel.selectedTransactions.collectAsState()
    val reportText by viewModel.reportText.collectAsState()
    val context = LocalContext.current

    var showCustomerDialog by rememberSaveable { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var transactionMode by remember { mutableStateOf<TransactionMode?>(null) }
    var showDateRangeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Grama-Khata", fontWeight = FontWeight.Bold)
                        Text(
                            text = selectedCustomer?.name ?: "Digital village ledger",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (selectedCustomer != null) {
                        TextButton(onClick = viewModel::clearSelection) {
                            Text("Back")
                        }
                    }
                },
                actions = {
                    if (selectedCustomer != null) {
                        TextButton(onClick = { editingCustomer = selectedCustomer }) {
                            Text("Edit")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            selectedCustomer?.let { customer ->
                DetailBottomBar(
                    onGive = { transactionMode = TransactionMode.Give },
                    onTake = { transactionMode = TransactionMode.Take },
                    onReminder = {
                        val due = customers.firstOrNull { it.customerId == customer.id }
                        context.sendWhatsAppReminder(reminderText(customer.name, due?.balancePaise ?: 0))
                    }
                )
            } ?: DashboardBottomBar(
                onAddCustomer = { showCustomerDialog = true },
                onReport = viewModel::generateDailyReport
            )
        }
    ) { padding ->
        selectedCustomer?.let { customer ->
            val balance = customers.firstOrNull { it.customerId == customer.id }
            CustomerDetailScreen(
                modifier = Modifier.padding(padding),
                customer = customer,
                balance = balance,
                transactions = transactions,
                onSms = {
                    context.sendSmsReminder(
                        customer.phone,
                        reminderText(customer.name, balance?.balancePaise ?: 0)
                    )
                },
                onWhatsApp = {
                    context.sendWhatsAppReminder(
                        reminderText(customer.name, balance?.balancePaise ?: 0)
                    )
                },
                onDownloadReport = { showDateRangeDialog = true },
                onDelete = { viewModel.deleteCustomer(customer) }
            )
        } ?: DashboardScreen(
            modifier = Modifier.padding(padding),
            customers = customers,
            onCustomerClick = viewModel::selectCustomer,
            onAddCustomer = { showCustomerDialog = true }
        )
    }

    if (showCustomerDialog) {
        CustomerDialog(
            title = "Add customer",
            initialName = "",
            initialPhone = "",
            initialPhotoUri = null,
            onDismiss = { showCustomerDialog = false },
            onSave = { name, phone, photoUri ->
                viewModel.addCustomer(name, phone, photoUri)
                showCustomerDialog = false
            }
        )
    }

    editingCustomer?.let { customer ->
        CustomerDialog(
            title = "Edit customer",
            initialName = customer.name,
            initialPhone = customer.phone,
            initialPhotoUri = customer.photoUri,
            onDismiss = { editingCustomer = null },
            onSave = { name, phone, photoUri ->
                viewModel.updateCustomer(customer, name, phone, photoUri)
                editingCustomer = null
            }
        )
    }

    transactionMode?.let { mode ->
        selectedCustomer?.let { customer ->
            TransactionDialog(
                mode = mode,
                onDismiss = { transactionMode = null },
                onSave = { amountPaise, note ->
                    when (mode) {
                        TransactionMode.Give -> viewModel.recordCredit(customer.id, amountPaise, note)
                        TransactionMode.Take -> viewModel.recordPayment(customer.id, amountPaise, note)
                    }
                    transactionMode = null
                }
            )
        }
    }

    reportText?.let { report ->
        ReportDialog(
            report = report,
            onDismiss = viewModel::clearReport,
            onShare = { context.shareText("Report", report) }
        )
    }

    if (showDateRangeDialog) {
        DateRangeDialog(
            onDismiss = { showDateRangeDialog = false },
            onConfirm = { start: Long, end: Long ->
                selectedCustomer?.id?.let { id ->
                    viewModel.generateCustomerReport(id, start, end)
                }
                showDateRangeDialog = false
            }
        )
    }
}

@Composable
private fun DateRangeDialog(onDismiss: () -> Unit, onConfirm: (Long, Long) -> Unit) {
    var startDateStr by remember { mutableStateOf("") }
    var endDateStr by remember { mutableStateOf("") }
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Date Range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Format: DD/MM/YYYY", style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(
                    value = startDateStr,
                    onValueChange = { startDateStr = it },
                    label = { Text("Start Date") },
                    placeholder = { Text("e.g. 01/01/2024") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = endDateStr,
                    onValueChange = { endDateStr = it },
                    label = { Text("End Date") },
                    placeholder = { Text("e.g. 31/01/2024") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val start = dateFormat.parse(startDateStr)?.time ?: 0L
                        val end = dateFormat.parse(endDateStr)?.let {
                            val cal = Calendar.getInstance()
                            cal.time = it
                            cal.set(Calendar.HOUR_OF_DAY, 23)
                            cal.set(Calendar.MINUTE, 59)
                            cal.set(Calendar.SECOND, 59)
                            cal.timeInMillis
                        } ?: Long.MAX_VALUE
                        onConfirm(start, end)
                    } catch (e: Exception) {
                        // Handle error or show toast
                    }
                },
                enabled = startDateStr.isNotBlank() && endDateStr.isNotBlank()
            ) {
                Text("Generate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun LoginScreen(onAuthenticate: (String) -> Boolean) {
    var pin by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Enter PIN",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Please enter your 4-digit security PIN",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            pin = it
                            error = false
                            if (it.length == 4) {
                                if (!onAuthenticate(it)) {
                                    error = true
                                    pin = ""
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("PIN") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = error,
                    supportingText = if (error) {
                        { Text("Invalid PIN. Please try again.") }
                    } else null
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index < pin.length) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    modifier: Modifier,
    customers: List<CustomerBalance>,
    onCustomerClick: (Long) -> Unit,
    onAddCustomer: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(customers, query) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) customers else customers.filter {
            it.name.contains(trimmed, ignoreCase = true) || it.phone.contains(trimmed)
        }
    }
    val totalGiven = customers.sumOf { it.totalCreditPaise }
    val totalCollected = customers.sumOf { it.totalPaymentPaise }
    val totalBalance = customers.sumOf { it.balancePaise }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SummaryPanel(
                totalGiven = totalGiven,
                totalCollected = totalCollected,
                totalBalance = totalBalance,
                customerCount = customers.size
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search customer or phone") }
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyLedger(onAddCustomer = onAddCustomer)
            }
        } else {
            items(filtered, key = { it.customerId }) { customer ->
                CustomerRow(customer = customer, onClick = { onCustomerClick(customer.customerId) })
            }
        }
    }
}

@Composable
private fun SummaryPanel(
    totalGiven: Long,
    totalCollected: Long,
    totalBalance: Long,
    customerCount: Int
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Total amount given",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.76f),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = totalGiven.formatRupees(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryInfoItem("Total Customers", "$customerCount")
                SummaryInfoItem("Money collected", totalCollected.formatRupees())
                SummaryInfoItem("Balance amount", totalBalance.formatRupees())
            }
        }
    }
}

@Composable
private fun SummaryInfoItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.76f),
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyLedger(onAddCustomer: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "No customers yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Button(onClick = onAddCustomer) {
                Text("Add first customer")
            }
        }
    }
}

@Composable
private fun CustomerRow(customer: CustomerBalance, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CustomerAvatar(name = customer.name, photoUri = customer.photoUri, size = 48)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    customer.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    customer.phone.ifBlank { "No phone number" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = customer.balancePaise.formatRupees(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (customer.balancePaise > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    },
                    fontWeight = FontWeight.Bold
                )
                Text("Net due", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CustomerDetailScreen(
    modifier: Modifier,
    customer: CustomerEntity,
    balance: CustomerBalance?,
    transactions: List<TransactionEntity>,
    onSms: () -> Unit,
    onWhatsApp: () -> Unit,
    onDownloadReport: () -> Unit,
    onDelete: () -> Unit
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CustomerHeader(customer = customer, balance = balance)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    enabled = customer.phone.isNotBlank()
                ) {
                    Text("WhatsApp")
                }
                OutlinedButton(
                    onClick = onSms,
                    modifier = Modifier.weight(1f),
                    enabled = customer.phone.isNotBlank()
                ) {
                    Text("SMS")
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onDownloadReport,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Download Statement")
            }
        }

        item {
            Text(
                "Transactions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (transactions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        "No credit or payment recorded yet",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { transaction ->
                TransactionRow(transaction = transaction)
            }
        }

        item {
            OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete customer")
            }
        }
    }
}

@Composable
private fun CustomerHeader(customer: CustomerEntity, balance: CustomerBalance?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomerAvatar(name = customer.name, photoUri = customer.photoUri, size = 64)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        customer.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        customer.phone.ifBlank { "No phone number" },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("Net Due", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        (balance?.balancePaise ?: 0).formatRupees(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if ((balance?.balancePaise ?: 0) > 0) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        }
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Given ${balance?.totalCreditPaise?.formatRupees() ?: 0L.formatRupees()}")
                    Text("Paid ${balance?.totalPaymentPaise?.formatRupees() ?: 0L.formatRupees()}")
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(transaction: TransactionEntity) {
    val isCredit = transaction.type == TRANSACTION_CREDIT
    val date = remember(transaction.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(transaction.createdAt)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCredit) MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isCredit) "+" else "-", fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isCredit) "Give credit" else "Take payment",
                    fontWeight = FontWeight.SemiBold
                )
                Text(date, style = MaterialTheme.typography.bodySmall)
                if (transaction.note.isNotBlank()) {
                    Text(
                        transaction.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                transaction.amountPaise.formatRupees(),
                fontWeight = FontWeight.Bold,
                color = if (isCredit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun DashboardBottomBar(onAddCustomer: () -> Unit, onReport: () -> Unit) {
    BottomAppBar(containerColor = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(onClick = onAddCustomer, modifier = Modifier.weight(1f)) {
                Text("Add Customer")
            }
            FilledTonalButton(onClick = onReport, modifier = Modifier.weight(1f)) {
                Text("Daily Report")
            }
        }
    }
}

@Composable
private fun DetailBottomBar(onGive: () -> Unit, onTake: () -> Unit, onReminder: () -> Unit) {
    BottomAppBar(containerColor = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = onGive, modifier = Modifier.weight(1f)) {
                Text("+ Give")
            }
            FilledTonalButton(onClick = onTake, modifier = Modifier.weight(1f)) {
                Text("- Take")
            }
            OutlinedButton(onClick = onReminder, modifier = Modifier.weight(1f)) {
                Text("Remind")
            }
        }
    }
}

@Composable
private fun CustomerDialog(
    title: String,
    initialName: String,
    initialPhone: String,
    initialPhotoUri: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(initialName) }
    var phone by rememberSaveable { mutableStateOf(initialPhone) }
    var photoUri by rememberSaveable { mutableStateOf(initialPhotoUri) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            photoUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomerAvatar(name = name.ifBlank { "Customer" }, photoUri = photoUri, size = 56)
                    OutlinedButton(onClick = { imagePicker.launch(arrayOf("image/*")) }) {
                        Text("Photo")
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, photoUri) },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun TransactionDialog(
    mode: TransactionMode,
    onDismiss: () -> Unit,
    onSave: (Long, String) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    val amountPaise = amount.toPaiseOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (mode == TransactionMode.Give) "Give credit" else "Take payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    prefix = { Text("Rs") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { amountPaise?.let { onSave(it, note) } },
                enabled = amountPaise != null
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ReportDialog(report: String, onDismiss: () -> Unit, onShare: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Report") },
        text = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = report,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(onClick = onShare) {
                Text("Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun CustomerAvatar(name: String, photoUri: String?, size: Int) {
    val image by rememberImageBitmap(photoUri)
    val initials = remember(name) {
        name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "?" }
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            Image(
                bitmap = image!!,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                initials,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun reminderText(name: String, balancePaise: Long): String {
    return "Namaskara $name, your due at Grama-Khata Store is ${balancePaise.coerceAtLeast(0).formatRupees()}."
}
