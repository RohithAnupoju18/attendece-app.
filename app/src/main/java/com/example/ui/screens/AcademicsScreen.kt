package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.Assignment
import com.example.data.database.ExamResult
import com.example.data.database.TimetableSlot
import com.example.ui.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicsScreen(viewModel: ErpViewModel, modifier: Modifier = Modifier) {
    val timetable by viewModel.timetable.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    val examResults by viewModel.examResults.collectAsState()
    val profile by viewModel.profile.collectAsState()

    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Timetable", "Assignments", "Exams & Results")

    // Assignment Submission Dialog State
    var showSubmitDialog by remember { mutableStateOf(false) }
    var activeAssignmentId by remember { mutableStateOf(-1) }
    var activeAssignmentTitle by remember { mutableStateOf("") }
    var fileNameInput by remember { mutableStateOf("") }

    // Hall Ticket Dialog State
    var showHallTicketDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Tab row
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            when (selectedTab) {
                0 -> TimetableTab(timetable = timetable)
                1 -> AssignmentsTab(
                    assignments = assignments,
                    onSubmitClick = { id, title ->
                        activeAssignmentId = id
                        activeAssignmentTitle = title
                        fileNameInput = "project_${title.lowercase().replace(" ", "_")}.zip"
                        showSubmitDialog = true
                    }
                )
                2 -> ExamsTab(
                    results = examResults,
                    onViewHallTicket = { showHallTicketDialog = true }
                )
            }
        }
    }

    // Submission Dialog
    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Upload Assignment File") },
            text = {
                Column {
                    Text(
                        text = "Submitting for: $activeAssignmentTitle",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your submission will undergo Campus AI Plagiarism Detection before grading.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = fileNameInput,
                        onValueChange = { fileNameInput = it },
                        label = { Text("Zip/PDF File Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (fileNameInput.isBlank()) {
                            Toast.makeText(context, "Please specify a file name", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.submitAssignment(activeAssignmentId, fileNameInput)
                            Toast.makeText(context, "Assignment submitted successfully!", Toast.LENGTH_SHORT).show()
                            showSubmitDialog = false
                        }
                    }
                ) {
                    Text("Upload & Scan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Hall Ticket Dialog
    if (showHallTicketDialog) {
        AlertDialog(
            onDismissRequest = { showHallTicketDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Digital Hall Ticket")
                    IconButton(onClick = { showHallTicketDialog = false }) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header inside printable pass
                    Text(
                        text = "CAMPUS EXAMINATIONS PORTAL",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ADMIT CARD - SEMESTER END EXAMS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Student details inside ticket
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("STUDENT:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(profile?.name ?: "Rohit Anupoju", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text("ROLL NUMBER:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(profile?.rollNo ?: "22CSE108", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text("BRANCH:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text(profile?.branch ?: "AI & Machine Learning", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }

                        // Barcode mockup
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode,
                                contentDescription = "Hall Ticket Barcode",
                                tint = Color.Black,
                                modifier = Modifier.size(72.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("HT-2026-0041", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.LightGray)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Schedule
                    Text(
                        text = "EXAMINATION CENTERS & ROOM SCHEDULER:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.DarkGray,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Mobile App Dev: 2026-07-20", fontSize = 10.sp, color = Color.Black)
                            Text("Room 302 | Seat A-24", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Machine Learning: 2026-07-22", fontSize = 10.sp, color = Color.Black)
                            Text("LH 101 | Seat B-12", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Software Eng: 2026-07-24", fontSize = 10.sp, color = Color.Black)
                            Text("Room 102 | Seat C-14", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Important Note: Please report to your assigned room 30 minutes before examinations with a printed copy of this एडमिट card.",
                        fontSize = 8.sp,
                        color = Color.Red,
                        lineHeight = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, "Hall Ticket downloaded as PDF to Device!", Toast.LENGTH_SHORT).show()
                        showHallTicketDialog = false
                    }
                ) {
                    Text("Download PDF")
                }
            }
        )
    }
}

@Composable
fun TimetableTab(timetable: List<TimetableSlot>) {
    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    var selectedDay by remember { mutableStateOf("Monday") }

    Column {
        // Horizontal Day Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEach { day ->
                val selected = selectedDay == day
                FilterChip(
                    selected = selected,
                    onClick = { selectedDay = day },
                    label = { Text(day.substring(0, 3)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Classes for selected day
        val dayClasses = timetable.filter { it.dayOfWeek == selectedDay }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (dayClasses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No classes scheduled for $selectedDay.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                items(dayClasses) { slot ->
                    ClassScheduleItem(slot = slot)
                }
            }
        }
    }
}

@Composable
fun AssignmentsTab(
    assignments: List<Assignment>,
    onSubmitClick: (Int, String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(assignments) { item ->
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
                            text = item.subject,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when (item.status) {
                                        "Submitted" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        "Graded" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when (item.status) {
                                    "Submitted" -> MaterialTheme.colorScheme.tertiary
                                    "Graded" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Deadline: ${item.deadline}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            if (item.status == "Submitted") {
                                Text(
                                    text = "File: ${item.submittedFile}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "AI Plagiarism: ${item.plagiarismScore}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.plagiarismScore > 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                            } else if (item.status == "Graded") {
                                Text(
                                    text = "Marks: ${item.marksEarned}/${item.maxMarks}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Feedback: ${item.feedback}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        if (item.status == "Pending") {
                            Button(
                                onClick = { onSubmitClick(item.id, item.title) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(imageVector = Icons.Rounded.CloudUpload, contentDescription = "Upload")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Upload")
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Done",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamsTab(
    results: List<ExamResult>,
    onViewHallTicket: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Hall ticket download card
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ConfirmationNumber,
                        contentDescription = "Ticket",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Semester End Hall Ticket",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Download or view your certified admit pass for the exams.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Button(
                        onClick = onViewHallTicket,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Admit Pass")
                    }
                }
            }
        }

        item {
            Text(
                text = "Grades & Results Board",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(results) { res ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = res.examType,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.subject,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Exam Date: ${res.examDate} • Hall Ticket: ${res.hallTicketNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Room: ${res.roomNumber} • Seat: ${res.seatNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }

                    // Score Circle
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = res.grade,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${res.marks}/${res.maxMarks}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}
