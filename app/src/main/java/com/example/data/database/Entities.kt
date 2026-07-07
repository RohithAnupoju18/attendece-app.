package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfile(
    @PrimaryKey val rollNo: String,
    val name: String,
    val email: String,
    val phone: String,
    val photoUrl: String,
    val department: String,
    val branch: String,
    val semester: String,
    val cgpa: Double,
    val attendancePercentage: Double,
    val parentsName: String,
    val address: String,
    val emergencyContact: String,
    val aadhaar: String,
    val pan: String,
    val resumeUrl: String,
    val skills: String, // Comma-separated
    val achievements: String // Comma-separated
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val date: String,
    val status: String, // "Present", "Absent", "Leave"
    val remarks: String,
    val facultyName: String
)

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val subject: String,
    val time: String, // "09:00 AM - 10:00 AM"
    val classroom: String,
    val facultyName: String,
    val isLab: Boolean = false
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val description: String,
    val deadline: String,
    val status: String, // "Pending", "Submitted", "Graded"
    val marksEarned: Int = 0,
    val maxMarks: Int = 100,
    val feedback: String = "",
    val plagiarismScore: Int = 0, // 0 to 100
    val submittedFile: String = ""
)

@Entity(tableName = "exam_results")
data class ExamResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val examType: String, // "Internal", "Mid", "Semester"
    val subject: String,
    val marks: Int,
    val maxMarks: Int = 100,
    val grade: String,
    val examDate: String,
    val roomNumber: String,
    val seatNumber: String,
    val hallTicketNumber: String
)

@Entity(tableName = "fees_records")
data class FeeRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val totalAmount: Double,
    val dueAmount: Double,
    val status: String, // "Paid", "Pending", "Partially Paid"
    val dueDate: String,
    val paymentHistoryJson: String // String format list of payments
)

@Entity(tableName = "library_books")
data class LibraryBook(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val author: String,
    val isbn: String,
    val category: String,
    val status: String, // "Available", "Borrowed", "Reserved"
    val dueDate: String = "",
    val fineAmount: Double = 0.0
)

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,
    val category: String, // "Notice", "Academic", "Event", "Placement"
    val authorRole: String
)

@Entity(tableName = "support_tickets")
data class SupportTicket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "Hostel", "Transport", "Accounts", "Academic", "Library", "Technical"
    val subject: String,
    val description: String,
    val status: String, // "Open", "In Progress", "Resolved"
    val dateCreated: String,
    val replyText: String = ""
)

@Entity(tableName = "club_events")
data class ClubEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clubName: String,
    val eventName: String,
    val description: String,
    val date: String,
    val location: String,
    val registrationStatus: String, // "Not Registered", "Registered"
    val ticketCode: String = "",
    val certificateCode: String = ""
)

@Entity(tableName = "placement_jobs")
data class PlacementJob(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val companyName: String,
    val role: String,
    val packageInfo: String, // "12 LPA", etc.
    val eligibility: String,
    val deadline: String,
    val registrationStatus: String, // "Not Registered", "Registered", "Shortlisted", "Selected"
    val interviewDate: String = ""
)

@Entity(tableName = "hostel_info")
data class HostelInfo(
    @PrimaryKey val id: Int = 1,
    val hostelName: String,
    val roomNumber: String,
    val roomType: String,
    val attendancePercentage: Double,
    val messMenuJson: String, // Mess menu JSON or readable text representation
    val complaintsJson: String // Log of complaints
)
