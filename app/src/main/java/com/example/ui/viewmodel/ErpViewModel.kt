package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.api.GeminiService
import com.example.data.repository.ErpRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ErpViewModel(application: Application, private val repository: ErpRepository) : AndroidViewModel(application) {

    // Active User Role
    private val _currentRole = MutableStateFlow("Student")
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    fun switchRole(role: String) {
        _currentRole.value = role
    }

    // AI Chat History
    private val _chatMessages = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf(
            "Hi Rohit! I'm CampusAI, your direct portal to the university ERP database. Ask me anything about your timetable, CGPA, library books, or fee payments!" to false
        )
    )
    val chatMessages: StateFlow<List<Pair<String, Boolean>>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Observable States from Repository
    val profile: StateFlow<StudentProfile?> = repository.studentProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val attendance: StateFlow<List<AttendanceRecord>> = repository.attendanceRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetable: StateFlow<List<TimetableSlot>> = repository.timetableSlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignments: StateFlow<List<Assignment>> = repository.assignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examResults: StateFlow<List<ExamResult>> = repository.examResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fees: StateFlow<List<FeeRecord>> = repository.feeRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val libraryBooks: StateFlow<List<LibraryBook>> = repository.libraryBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<Announcement>> = repository.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportTickets: StateFlow<List<SupportTicket>> = repository.supportTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clubEvents: StateFlow<List<ClubEvent>> = repository.clubEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val placementJobs: StateFlow<List<PlacementJob>> = repository.placementJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hostelInfo: StateFlow<HostelInfo?> = repository.hostelInfo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // Actions
    fun submitAssignment(assignmentId: Int, fileName: String) {
        viewModelScope.launch {
            val currentList = assignments.value
            val match = currentList.find { it.id == assignmentId }
            if (match != null) {
                // Simulate submission
                val updated = match.copy(
                    status = "Submitted",
                    submittedFile = fileName,
                    plagiarismScore = (2..12).random() // Mock AI Plagiarism Detection
                )
                repository.updateAssignment(updated)
            }
        }
    }

    fun payFee(feeId: Int, amountPaid: Double) {
        viewModelScope.launch {
            val feeList = fees.value
            val match = feeList.find { it.id == feeId }
            if (match != null) {
                val newDue = (match.dueAmount - amountPaid).coerceAtLeast(0.0)
                val newStatus = if (newDue == 0.0) "Paid" else "Partially Paid"
                
                val txn = "{\"date\":\"${getTodayString()}\",\"amount\":$amountPaid,\"method\":\"UPI Payment (GPay/PhonePe)\",\"txnId\":\"TXN${(100000..999999).random()}\"}"
                val currentHistory = match.paymentHistoryJson
                val updatedHistory = if (currentHistory.isEmpty() || currentHistory == "[]") {
                    "[$txn]"
                } else {
                    currentHistory.substring(0, currentHistory.length - 1) + ",$txn]"
                }

                val updated = match.copy(
                    dueAmount = newDue,
                    status = newStatus,
                    paymentHistoryJson = updatedHistory
                )
                repository.updateFeeRecord(updated)
            }
        }
    }

    fun borrowBook(bookId: Int) {
        viewModelScope.launch {
            val bookList = libraryBooks.value
            val match = bookList.find { it.id == bookId }
            if (match != null) {
                val calendar = java.util.Calendar.getInstance()
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 14) // 14 days due
                val dueStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

                val updated = match.copy(
                    status = "Borrowed",
                    dueDate = dueStr,
                    fineAmount = 0.0
                )
                repository.updateLibraryBook(updated)
            }
        }
    }

    fun reserveBook(bookId: Int) {
        viewModelScope.launch {
            val bookList = libraryBooks.value
            val match = bookList.find { it.id == bookId }
            if (match != null) {
                val updated = match.copy(
                    status = "Reserved"
                )
                repository.updateLibraryBook(updated)
            }
        }
    }

    fun renewBook(bookId: Int) {
        viewModelScope.launch {
            val bookList = libraryBooks.value
            val match = bookList.find { it.id == bookId }
            if (match != null && match.status == "Borrowed") {
                val currentDueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(match.dueDate) ?: Date()
                val calendar = java.util.Calendar.getInstance()
                calendar.time = currentDueDate
                calendar.add(java.util.Calendar.DAY_OF_YEAR, 7) // Add 7 days
                val dueStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

                val updated = match.copy(
                    dueDate = dueStr,
                    fineAmount = 0.0 // Waive fine upon renewal
                )
                repository.updateLibraryBook(updated)
            }
        }
    }

    fun registerClubEvent(eventId: Int) {
        viewModelScope.launch {
            val events = clubEvents.value
            val match = events.find { it.id == eventId }
            if (match != null) {
                val code = "TICKET-CE-${(1000..9999).random()}"
                val updated = match.copy(
                    registrationStatus = "Registered",
                    ticketCode = code
                )
                repository.updateClubEvent(updated)
            }
        }
    }

    fun registerPlacementJob(jobId: Int) {
        viewModelScope.launch {
            val jobs = placementJobs.value
            val match = jobs.find { it.id == jobId }
            if (match != null) {
                val updated = match.copy(
                    registrationStatus = "Registered"
                )
                repository.updatePlacementJob(updated)
            }
        }
    }

    fun submitSupportTicket(category: String, subject: String, description: String) {
        viewModelScope.launch {
            val ticket = SupportTicket(
                category = category,
                subject = subject,
                description = description,
                status = "Open",
                dateCreated = getTodayString()
            )
            repository.addSupportTicket(ticket)
            
            // Simulate Help Desk automation / auto-reply from HOD/Admin in 5 seconds
            viewModelScope.launch {
                kotlinx.coroutines.delay(4000)
                val allT = repository.supportTickets.first()
                val latest = allT.firstOrNull { it.subject == subject && it.description == description }
                if (latest != null) {
                    val adminReply = when (category) {
                        "Hostel" -> "Ticket forwarded to Satpura Hostel Warden. Inspection scheduled tomorrow."
                        "Transport" -> "Assigned route manager to review bus timing delay feedback."
                        "Accounts" -> "Accounts desk: Adjustments are cleared on Thursdays. Please verify again then."
                        "Library" -> "Librarian: Fines can be waived if books are renewed online before lock limits."
                        else -> "CampusERP Help Desk: System ticket logged successfully. A coordinator has been assigned."
                    }
                    val updated = latest.copy(
                        status = "In Progress",
                        replyText = adminReply
                    )
                    repository.updateSupportTicket(updated)
                }
            }
        }
    }

    fun requestLeave(subject: String, date: String, reason: String) {
        viewModelScope.launch {
            val record = AttendanceRecord(
                subject = subject,
                date = date,
                status = "Leave",
                remarks = "Pending approval: $reason",
                facultyName = "Advisor Approval"
            )
            repository.addAttendanceRecord(record)
        }
    }

    fun submitHostelComplaint(complaintText: String) {
        viewModelScope.launch {
            val currentInfo = hostelInfo.value
            if (currentInfo != null) {
                val comp = "{\"date\":\"${getTodayString()}\", \"complaint\":\"$complaintText\", \"status\":\"Open\"}"
                val currentComp = currentInfo.complaintsJson
                val updatedComp = if (currentComp.isEmpty() || currentComp == "[]") {
                    "[$comp]"
                } else {
                    currentComp.substring(0, currentComp.length - 1) + ",$comp]"
                }

                val updated = currentInfo.copy(
                    complaintsJson = updatedComp
                )
                repository.updateHostelInfo(updated)
            }
        }
    }

    // Admin Controls
    fun addAnnouncement(title: String, content: String, category: String, authorRole: String) {
        viewModelScope.launch {
            val a = Announcement(
                title = title,
                content = content,
                date = getTodayString(),
                category = category,
                authorRole = authorRole
            )
            repository.addAnnouncement(a)
        }
    }

    fun updateStudentCgpa(newCgpa: Double) {
        viewModelScope.launch {
            val currentProfile = profile.value
            if (currentProfile != null) {
                val updated = currentProfile.copy(cgpa = newCgpa)
                repository.saveProfile(updated)
            }
        }
    }

    fun updateStudentAttendance(newPercentage: Double) {
        viewModelScope.launch {
            val currentProfile = profile.value
            if (currentProfile != null) {
                val updated = currentProfile.copy(attendancePercentage = newPercentage)
                repository.saveProfile(updated)
            }
        }
    }

    // AI Chat Engine
    fun sendAiMessage(promptText: String) {
        if (promptText.isBlank()) return
        
        // Add User Message
        val updatedHistory = _chatMessages.value.toMutableList()
        updatedHistory.add(promptText to true)
        _chatMessages.value = updatedHistory
        _isAiLoading.value = true

        viewModelScope.launch {
            // Build rich contextual database text for Gemini
            val contextBlock = buildContextBlock()
            val aiResponse = GeminiService.generateResponse(promptText, contextBlock)
            
            val finalHistory = _chatMessages.value.toMutableList()
            finalHistory.add(aiResponse to false)
            _chatMessages.value = finalHistory
            _isAiLoading.value = false
        }
    }

    private fun buildContextBlock(): String {
        val prof = profile.value
        val att = attendance.value
        val assign = assignments.value
        val feesList = fees.value
        val booksList = libraryBooks.value
        val slots = timetable.value

        val profileSummary = prof?.let {
            "Student name: ${it.name}, Roll: ${it.rollNo}, GPA: ${it.cgpa}, Dept: ${it.department}, Sem: ${it.semester}, Attendance Summary: ${it.attendancePercentage}%."
        } ?: "Profile unknown."

        val attSummary = att.take(4).joinToString("; ") { "${it.subject} on ${it.date}: ${it.status}" }
        val assignSummary = assign.joinToString("; ") { "${it.title} (${it.subject}) due ${it.deadline} status ${it.status}" }
        val feeSummary = feesList.joinToString("; ") { "${it.title}: total \$${it.totalAmount}, due \$${it.dueAmount} (${it.status})" }
        val bookSummary = booksList.filter { it.status != "Available" }.joinToString("; ") { "${it.title} status ${it.status} due ${it.dueDate}" }
        val timetableSummary = slots.filter { it.dayOfWeek == "Monday" }.joinToString("; ") { "${it.subject} at ${it.time} in ${it.classroom}" }

        return """
            [STUDENT PROFILE]
            $profileSummary
            
            [RECENT ATTENDANCE]
            $attSummary
            
            [ASSIGNMENTS & DEADLINES]
            $assignSummary
            
            [FEES STATUS]
            $feeSummary
            
            [BORROWED/RESERVED LIBRARY BOOKS]
            $bookSummary
            
            [MONDAY TIMETABLE SLOTS]
            $timetableSummary
        """.trimIndent()
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            "Chat cleared. I'm ready for your next question, Rohit!" to false
        )
    }

    fun updateSupportTicket(ticket: SupportTicket) {
        viewModelScope.launch {
            repository.updateSupportTicket(ticket)
        }
    }

    fun resolveSupportTicket(ticketId: Int, replyText: String) {
        viewModelScope.launch {
            val list = supportTickets.value
            val match = list.find { it.id == ticketId }
            if (match != null) {
                val updated = match.copy(
                    status = "Resolved",
                    replyText = replyText
                )
                repository.updateSupportTicket(updated)
            }
        }
    }

    private fun getTodayString(): String {
        return SimpleDateFormat("yyyy-MM-6", Locale.getDefault()).format(Date())
    }
}

class ErpViewModelFactory(
    private val application: Application,
    private val repository: ErpRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ErpViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ErpViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
