package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.FeeRecord
import com.example.data.database.LibraryBook
import com.example.data.database.SupportTicket
import com.example.ui.viewmodel.ErpViewModel
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(viewModel: ErpViewModel, modifier: Modifier = Modifier) {
    val fees by viewModel.fees.collectAsState()
    val libraryBooks by viewModel.libraryBooks.collectAsState()
    val tickets by viewModel.supportTickets.collectAsState()
    val hostelInfo by viewModel.hostelInfo.collectAsState()

    val context = LocalContext.current

    var selectedSection by remember { mutableIntStateOf(0) }
    val sections = listOf("Fees", "Library", "Help Desk", "Hostel & Bus")

    // Fee payment state
    var showPaymentSheet by remember { mutableStateOf(false) }
    var activeFeeRecord by remember { val ref: FeeRecord? = null; mutableStateOf(ref) }
    var payAmountInput by remember { mutableStateOf("") }

    // Library search state
    var searchQuery by remember { mutableStateOf("") }
    var showLibraryCard by remember { mutableStateOf(false) }

    // Support ticket states
    var ticketCategory by remember { mutableStateOf("Technical") }
    val categories = listOf("Technical", "Hostel", "Transport", "Accounts", "Academic", "Library")
    var ticketSubject by remember { mutableStateOf("") }
    var ticketDesc by remember { mutableStateOf("") }

    // Hostel complaint state
    var hostelComplaintInput by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        // Scrollable chip selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEachIndexed { index, name ->
                FilterChip(
                    selected = selectedSection == index,
                    onClick = { selectedSection = index },
                    label = { Text(name) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            when (selectedSection) {
                0 -> FeesTab(
                    fees = fees,
                    onPayClick = { record ->
                        activeFeeRecord = record
                        payAmountInput = record.dueAmount.toString()
                        showPaymentSheet = true
                    }
                )
                1 -> LibraryTab(
                    books = libraryBooks,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onBorrow = { viewModel.borrowBook(it) },
                    onReserve = { viewModel.reserveBook(it) },
                    onRenew = { viewModel.renewBook(it) },
                    showLibraryCard = showLibraryCard,
                    onToggleLibraryCard = { showLibraryCard = !showLibraryCard }
                )
                2 -> HelpDeskTab(
                    tickets = tickets,
                    categories = categories,
                    ticketCategory = ticketCategory,
                    onCategoryChange = { ticketCategory = it },
                    ticketSubject = ticketSubject,
                    onSubjectChange = { ticketSubject = it },
                    ticketDesc = ticketDesc,
                    onDescChange = { ticketDesc = it },
                    onSubmitTicket = {
                        if (ticketSubject.isBlank() || ticketDesc.isBlank()) {
                            Toast.makeText(context, "Please enter subject and details", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.submitSupportTicket(ticketCategory, ticketSubject, ticketDesc)
                            Toast.makeText(context, "Support ticket logged successfully!", Toast.LENGTH_SHORT).show()
                            ticketSubject = ""
                            ticketDesc = ""
                        }
                    }
                )
                3 -> HostelTransportTab(
                    hostelInfo = hostelInfo,
                    hostelComplaintInput = hostelComplaintInput,
                    onComplaintChange = { hostelComplaintInput = it },
                    onSubmitComplaint = {
                        if (hostelComplaintInput.isBlank()) {
                            Toast.makeText(context, "Enter a complaint description", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.submitHostelComplaint(hostelComplaintInput)
                            Toast.makeText(context, "Hostel complaint registered!", Toast.LENGTH_SHORT).show()
                            hostelComplaintInput = ""
                        }
                    }
                )
            }
        }
    }

    // Payment Sheet Dialog
    if (showPaymentSheet && activeFeeRecord != null) {
        val record = activeFeeRecord!!
        AlertDialog(
            onDismissRequest = { showPaymentSheet = false },
            title = { Text("College Payment Portal") },
            text = {
                Column {
                    Text(
                        text = record.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Amount: $${record.totalAmount}")
                    Text("Current Outstanding Due: $${record.dueAmount}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = payAmountInput,
                        onValueChange = { payAmountInput = it },
                        label = { Text("Amount to Pay ($)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = payAmountInput.toDoubleOrNull()
                        if (amount == null || amount <= 0.0 || amount > record.dueAmount) {
                            Toast.makeText(context, "Invalid amount specified", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.payFee(record.id, amount)
                            Toast.makeText(context, "Payment transaction successful!", Toast.LENGTH_LONG).show()
                            showPaymentSheet = false
                        }
                    }
                ) {
                    Text("Pay via UPI / Card")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentSheet = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

data class PaymentHistoryItem(val amount: Double, val date: String, val txnId: String)

@Composable
fun FeesTab(fees: List<FeeRecord>, onPayClick: (FeeRecord) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(fees) { record ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = record.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when (record.status) {
                                        "Paid" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        "Partially Paid" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = record.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (record.status) {
                                    "Paid" -> MaterialTheme.colorScheme.tertiary
                                    "Partially Paid" -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Billing:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("$${record.totalAmount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Outstanding Due:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text("$${record.dueAmount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (record.dueAmount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary)
                        }
                        Column {
                            Text("Due Date:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            Text(record.dueDate, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Display Transaction Logs if available
                    if (record.paymentHistoryJson.isNotEmpty() && record.paymentHistoryJson != "[]") {
                        val historyList = remember(record.paymentHistoryJson) {
                            val items = mutableListOf<PaymentHistoryItem>()
                            try {
                                val arr = JSONArray(record.paymentHistoryJson)
                                for (i in 0 until arr.length()) {
                                    val obj = arr.getJSONObject(i)
                                    items.add(
                                        PaymentHistoryItem(
                                            amount = obj.optDouble("amount"),
                                            date = obj.optString("date"),
                                            txnId = obj.optString("txnId")
                                        )
                                    )
                                }
                            } catch (e: Exception) {
                                // ignore
                            }
                            items
                        }

                        Text(
                            text = "Payment Receipts / Logs:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        historyList.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Paid $${item.amount} on ${item.date}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Text("ID: ${item.txnId}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (record.dueAmount > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onPayClick(record) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.Payment, contentDescription = "Pay")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pay Outstanding Balance")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryTab(
    books: List<LibraryBook>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBorrow: (Int) -> Unit,
    onReserve: (Int) -> Unit,
    onRenew: (Int) -> Unit,
    showLibraryCard: Boolean,
    onToggleLibraryCard: () -> Unit
) {
    val filteredBooks = books.filter {
        it.title.contains(searchQuery, ignoreCase = true) || it.author.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Search & Library Card trigger
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search") },
                    placeholder = { Text("Search title, author or ISBN...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = onToggleLibraryCard,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
                        .size(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "Library Pass",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Expanded Digital Library Card
        if (showLibraryCard) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CAMPUS METROPOLITAN LIBRARY",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "OFFICIAL DIGITAL BORROWING ID",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Fake barcode lines
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color.Black, Color.White, Color.Black, Color.White, Color.Black, Color.White, Color.Black, Color.Black, Color.White, Color.Black),
                                        start = Offset(0f, 0f),
                                        end = Offset(400f, 0f)
                                    )
                                )
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "* 22CSE108 *",
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Scan barcode at self-checkout kiosk to borrow books instantly.",
                            fontSize = 9.sp,
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        items(filteredBooks) { book ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "By ${book.author} | ISBN: ${book.isbn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        // Status pill
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when (book.status) {
                                        "Available" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        "Borrowed" -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = book.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (book.status) {
                                    "Available" -> MaterialTheme.colorScheme.tertiary
                                    "Borrowed" -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.secondary
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (book.status == "Borrowed") {
                        Text(
                            text = "Due back on: ${book.dueDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                        if (book.fineAmount > 0.0) {
                            Text(
                                text = "Outstanding Fine: $${book.fineAmount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { onRenew(book.id) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Renew (Ext 7 Days)")
                        }
                    } else if (book.status == "Available") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onBorrow(book.id) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Borrow Book")
                            }
                            OutlinedButton(
                                onClick = { onReserve(book.id) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Reserve")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpDeskTab(
    tickets: List<SupportTicket>,
    categories: List<String>,
    ticketCategory: String,
    onCategoryChange: (String) -> Unit,
    ticketSubject: String,
    onSubjectChange: (String) -> Unit,
    ticketDesc: String,
    onDescChange: (String) -> Unit,
    onSubmitTicket: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Log ticket form
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Create Support Ticket",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Select Emulator
                    Text("Select Department:", style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.take(3).forEach { cat ->
                            FilterChip(
                                selected = ticketCategory == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.drop(3).forEach { cat ->
                            FilterChip(
                                selected = ticketCategory == cat,
                                onClick = { onCategoryChange(cat) },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = ticketSubject,
                        onValueChange = onSubjectChange,
                        label = { Text("Subject (Short summary)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ticketDesc,
                        onValueChange = onDescChange,
                        label = { Text("Describe your issue details...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onSubmitTicket,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Add, contentDescription = "Create")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Help Ticket")
                    }
                }
            }
        }

        item {
            Text(
                text = "My Help Tickets History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (tickets.isEmpty()) {
            item {
                Text(
                    text = "No tickets created yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {
            items(tickets) { ticket ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text(ticket.category) }
                            )
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = when (ticket.status) {
                                            "Resolved" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                            "In Progress" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                            else -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = ticket.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when (ticket.status) {
                                        "Resolved" -> MaterialTheme.colorScheme.tertiary
                                        "In Progress" -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ticket.subject,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ticket.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Created on: ${ticket.dateCreated}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )

                        if (ticket.replyText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Agent/Admin Feedback:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = ticket.replyText,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HostelTransportTab(
    hostelInfo: com.example.data.database.HostelInfo?,
    hostelComplaintInput: String,
    onComplaintChange: (String) -> Unit,
    onSubmitComplaint: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Hostel Room card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = hostelInfo?.hostelName ?: "Satpura Boys Hostel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Room: ${hostelInfo?.roomNumber ?: "B-304"} | ${hostelInfo?.roomType ?: "Triple Sharing (AC)"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Hostel Attendance rate: ${hostelInfo?.attendancePercentage ?: 94.2}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Mess Menu Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Today's Mess Menu (Satpura)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BREAKFAST:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Aloo Paratha, Curd, Tea", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LUNCH:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Veg Thali, Rice, Daal, Chapati", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DINNER:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Jeera Rice, Paneer Butter Masala", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Hostel Mess Complaint
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Submit Hostel/Mess Complaint",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = hostelComplaintInput,
                        onValueChange = onComplaintChange,
                        label = { Text("Details of Complaint...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onSubmitComplaint,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Log Hostel Complaint")
                    }
                }
            }
        }

        // Transport Section
        item {
            Text(
                text = "Campus Shuttle & Bus GPS Tracking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Route 12: Gachibowli Outer Loop",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Active Bus: TS-08-EB-4192",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF4CAF50), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("LIVE GPS", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mock Route Timeline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Rounded.School, contentDescription = "Campus", tint = MaterialTheme.colorScheme.primary)
                            Text("Campus Gate", fontSize = 9.sp)
                        }
                        
                        // Tracking Line representation
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .padding(horizontal = 4.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.6f) // Bus completed 60% of loop
                                    .height(4.dp)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Rounded.DirectionsBus, contentDescription = "Bus", tint = Color(0xFFFFB300))
                            Text("Wipro Circle", fontSize = 9.sp, color = Color(0xFFFFB300), fontWeight = FontWeight.Bold)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .padding(horizontal = 4.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Rounded.Home, contentDescription = "Hostel", tint = MaterialTheme.colorScheme.primary)
                            Text("Tech Town", fontSize = 9.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Estimated Arrival at Wipro Circle Stop: 12 minutes (Driver: Jagadish, +91 99281-22919)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
