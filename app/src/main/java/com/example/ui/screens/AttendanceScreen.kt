package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.AttendanceRecord
import com.example.ui.viewmodel.ErpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(viewModel: ErpViewModel, modifier: Modifier = Modifier) {
    val attendance by viewModel.attendance.collectAsState()
    val profile by viewModel.profile.collectAsState()
    
    val context = LocalContext.current

    // Calculate subject-wise metrics
    val subjectsList = listOf(
        "Mobile Application Development",
        "Machine Learning & Deep Learning",
        "Database Management Systems",
        "Software Engineering Practices"
    )

    // Form States for Leave Request
    var selectedSubject by remember { mutableStateOf(subjectsList.first()) }
    var leaveDate by remember { mutableStateOf("2026-07-08") }
    var leaveReason by remember { mutableStateOf("") }
    var showLeaveForm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Overall Attendance Gauge
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Attendance Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${profile?.attendancePercentage ?: 84.5}%",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Overall Academic Attendance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        // Apply for leave button
                        Button(
                            onClick = { showLeaveForm = !showLeaveForm },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.EditCalendar, contentDescription = "Leave")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Apply Leave", fontSize = 14.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Linear Gauge bar
                    val percentage = ((profile?.attendancePercentage ?: 84.5) / 100.0).toFloat()
                    LinearProgressIndicator(
                        progress = { percentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        strokeCap = StrokeCap.Round,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Must maintain above 75.0% to avoid academic block lists.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // Leave Form Expanded
        if (showLeaveForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Apply for Leave of Absence",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Subject Dropdown Emulator
                        Text("Select Subject:", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            subjectsList.take(2).forEach { sub ->
                                val selected = selectedSubject == sub
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSubject = sub },
                                    label = { Text(sub.split(" ").first(), maxLines = 1) }
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            subjectsList.drop(2).forEach { sub ->
                                val selected = selectedSubject == sub
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSubject = sub },
                                    label = { Text(sub.split(" ").first(), maxLines = 1) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Leave Date Input
                        OutlinedTextField(
                            value = leaveDate,
                            onValueChange = { leaveDate = it },
                            label = { Text("Leave Date (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Leave Reason Input
                        OutlinedTextField(
                            value = leaveReason,
                            onValueChange = { leaveReason = it },
                            label = { Text("Reason for Absence") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showLeaveForm = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (leaveReason.isBlank()) {
                                        Toast.makeText(context, "Please specify a reason", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.requestLeave(selectedSubject, leaveDate, leaveReason)
                                        Toast.makeText(context, "Leave applied successfully!", Toast.LENGTH_SHORT).show()
                                        leaveReason = ""
                                        showLeaveForm = false
                                    }
                                }
                            ) {
                                Text("Submit Request")
                            }
                        }
                    }
                }
            }
        }

        // Low Attendance Alert Warning (Triggered dynamically if any subject is < 75%)
        val subjectsData = subjectsList.map { subject ->
            val records = attendance.filter { it.subject == subject }
            val presentCount = records.count { it.status == "Present" }
            val leaveCount = records.count { it.status == "Leave" }
            val totalCount = records.size
            val percentage = if (totalCount > 0) {
                ((presentCount + leaveCount).toDouble() / totalCount.toDouble() * 100.0)
            } else {
                80.0 // Fallback
            }
            SubjectAttendanceMetric(subject, presentCount, records.count { it.status == "Absent" }, leaveCount, percentage)
        }

        val lowAttendanceSubjects = subjectsData.filter { it.percentage < 75.0 }
        if (lowAttendanceSubjects.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Warning",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Attendance Alert: Critically Low",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "The following subjects have attendance below the 75% limit:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            lowAttendanceSubjects.forEach {
                                Text(
                                    text = "• ${it.subject}: ${String.format("%.1f", it.percentage)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Please attend all remaining lectures or submit valid medical leave forms immediately.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // Subject Wise breakdown Title
        item {
            Text(
                text = "Subject-Wise Percentage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(subjectsData) { metric ->
            SubjectAttendanceCard(metric = metric)
        }

        // Recent Logs Title
        item {
            Text(
                text = "Recent Attendance Check-Ins",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (attendance.isEmpty()) {
            item {
                Text(
                    text = "No recent logs found.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {
            items(attendance) { record ->
                AttendanceRecordLogItem(record = record)
            }
        }
    }
}

data class SubjectAttendanceMetric(
    val subject: String,
    val present: Int,
    val absent: Int,
    val leaves: Int,
    val percentage: Double
)

@Composable
fun SubjectAttendanceCard(metric: SubjectAttendanceMetric) {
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
                    text = metric.subject,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${String.format("%.1f", metric.percentage)}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (metric.percentage < 75.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            val progress = (metric.percentage / 100.0).toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                strokeCap = StrokeCap.Round,
                color = if (metric.percentage < 75.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sub-stats (P/A/L counts)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Present: ${metric.present}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Absent: ${metric.absent}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Leaves: ${metric.leaves}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun AttendanceRecordLogItem(record: AttendanceRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (record.status) {
                    "Present" -> Icons.Rounded.CheckCircle
                    "Absent" -> Icons.Rounded.Cancel
                    else -> Icons.Rounded.EventNote
                }
                val iconColor = when (record.status) {
                    "Present" -> MaterialTheme.colorScheme.tertiary
                    "Absent" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.primary
                }

                Icon(
                    imageVector = icon,
                    contentDescription = record.status,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = record.subject,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "Date: ${record.date} • By ${record.facultyName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    if (record.remarks.isNotEmpty()) {
                        Text(
                            text = "Remarks: ${record.remarks}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .background(
                        color = when (record.status) {
                            "Present" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                            "Absent" -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = record.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (record.status) {
                        "Present" -> MaterialTheme.colorScheme.tertiary
                        "Absent" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.primary
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
