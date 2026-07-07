package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ErpRepository(private val appDao: AppDao) {

    // Profiles
    val studentProfile: Flow<StudentProfile?> = appDao.getStudentProfile()
    suspend fun saveProfile(profile: StudentProfile) = appDao.insertStudentProfile(profile)

    // Attendance
    val attendanceRecords: Flow<List<AttendanceRecord>> = appDao.getAttendanceRecords()
    suspend fun addAttendanceRecord(record: AttendanceRecord) = appDao.insertAttendanceRecord(record)

    // Timetable
    val timetableSlots: Flow<List<TimetableSlot>> = appDao.getTimetableSlots()
    suspend fun addTimetableSlot(slot: TimetableSlot) = appDao.insertTimetableSlot(slot)

    // Assignments
    val assignments: Flow<List<Assignment>> = appDao.getAssignments()
    suspend fun addAssignment(assignment: Assignment) = appDao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: Assignment) = appDao.updateAssignment(assignment)

    // Exams
    val examResults: Flow<List<ExamResult>> = appDao.getExamResults()
    suspend fun addExamResult(result: ExamResult) = appDao.insertExamResult(result)

    // Fees
    val feeRecords: Flow<List<FeeRecord>> = appDao.getFeeRecords()
    suspend fun addFeeRecord(record: FeeRecord) = appDao.insertFeeRecord(record)
    suspend fun updateFeeRecord(record: FeeRecord) = appDao.updateFeeRecord(record)

    // Library
    val libraryBooks: Flow<List<LibraryBook>> = appDao.getLibraryBooks()
    suspend fun addLibraryBook(book: LibraryBook) = appDao.insertLibraryBook(book)
    suspend fun updateLibraryBook(book: LibraryBook) = appDao.updateLibraryBook(book)

    // Announcements
    val announcements: Flow<List<Announcement>> = appDao.getAnnouncements()
    suspend fun addAnnouncement(announcement: Announcement) = appDao.insertAnnouncement(announcement)

    // Support Tickets
    val supportTickets: Flow<List<SupportTicket>> = appDao.getSupportTickets()
    suspend fun addSupportTicket(ticket: SupportTicket) = appDao.insertSupportTicket(ticket)
    suspend fun updateSupportTicket(ticket: SupportTicket) = appDao.updateSupportTicket(ticket)

    // Club Events
    val clubEvents: Flow<List<ClubEvent>> = appDao.getClubEvents()
    suspend fun addClubEvent(event: ClubEvent) = appDao.insertClubEvent(event)
    suspend fun updateClubEvent(event: ClubEvent) = appDao.updateClubEvent(event)

    // Placements
    val placementJobs: Flow<List<PlacementJob>> = appDao.getPlacementJobs()
    suspend fun addPlacementJob(job: PlacementJob) = appDao.insertPlacementJob(job)
    suspend fun updatePlacementJob(job: PlacementJob) = appDao.updatePlacementJob(job)

    // Hostel
    val hostelInfo: Flow<HostelInfo?> = appDao.getHostelInfo()
    suspend fun saveHostelInfo(info: HostelInfo) = appDao.insertHostelInfo(info)
    suspend fun updateHostelInfo(info: HostelInfo) = appDao.updateHostelInfo(info)

    // Prepopulate demo database
    suspend fun prepopulateIfEmpty() {
        val existingProfile = studentProfile.firstOrNull()
        if (existingProfile == null) {
            // Insert Default Profile
            val defaultProfile = StudentProfile(
                rollNo = "22CSE108",
                name = "Rohit Anupoju",
                email = "rohithanupoju18@gmail.com",
                phone = "+1 (555) 019-2834",
                photoUrl = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&q=80&w=200",
                department = "Computer Science & Engineering",
                branch = "AI & Machine Learning",
                semester = "6th Semester",
                cgpa = 9.24,
                attendancePercentage = 84.5,
                parentsName = "Prasad Anupoju",
                address = "Plot 42, Tech Park Enclave, Gachibowli, Hyderabad, TS, 500032",
                emergencyContact = "+1 (555) 019-9999",
                aadhaar = "9876 5432 1098",
                pan = "ABCDE1234F",
                resumeUrl = "rohit_resume_2026.pdf",
                skills = "Kotlin, Android SDK, Jetpack Compose, PyTorch, SQL, Python",
                achievements = "1st Place Smart Campus Hackathon, Dean's List Academic Excellence, Google Cloud Badge"
            )
            appDao.insertStudentProfile(defaultProfile)

            // Insert Attendance Records
            val list = listOf(
                AttendanceRecord(subject = "Mobile Application Development", date = "2026-07-06", status = "Present", remarks = "On time, great participation", facultyName = "Prof. S. R. Rao"),
                AttendanceRecord(subject = "Mobile Application Development", date = "2026-07-05", status = "Present", remarks = "", facultyName = "Prof. S. R. Rao"),
                AttendanceRecord(subject = "Mobile Application Development", date = "2026-07-02", status = "Absent", remarks = "Informed medical checkup", facultyName = "Prof. S. R. Rao"),
                AttendanceRecord(subject = "Machine Learning & Deep Learning", date = "2026-07-06", status = "Present", remarks = "Submitted quiz", facultyName = "Dr. Linda Johnson"),
                AttendanceRecord(subject = "Machine Learning & Deep Learning", date = "2026-07-04", status = "Present", remarks = "", facultyName = "Dr. Linda Johnson"),
                AttendanceRecord(subject = "Machine Learning & Deep Learning", date = "2026-07-03", status = "Present", remarks = "", facultyName = "Dr. Linda Johnson"),
                AttendanceRecord(subject = "Database Management Systems", date = "2026-07-05", status = "Present", remarks = "Engaged in SQL lab", facultyName = "Dr. Ramesh Verma"),
                AttendanceRecord(subject = "Database Management Systems", date = "2026-07-01", status = "Present", remarks = "", facultyName = "Dr. Ramesh Verma"),
                AttendanceRecord(subject = "Software Engineering Practices", date = "2026-07-06", status = "Present", remarks = "", facultyName = "Prof. Mark Davis"),
                AttendanceRecord(subject = "Software Engineering Practices", date = "2026-07-02", status = "Leave", remarks = "Approved Leave (Hackathon)", facultyName = "Prof. Mark Davis")
            )
            for (item in list) {
                appDao.insertAttendanceRecord(item)
            }

            // Insert Timetable Slots
            val timetable = listOf(
                TimetableSlot(dayOfWeek = "Monday", subject = "Mobile Application Development", time = "09:00 AM - 10:30 AM", classroom = "Room 302", facultyName = "Prof. S. R. Rao"),
                TimetableSlot(dayOfWeek = "Monday", subject = "Machine Learning & Deep Learning", time = "11:00 AM - 12:30 PM", classroom = "LH 101", facultyName = "Dr. Linda Johnson"),
                TimetableSlot(dayOfWeek = "Monday", subject = "Mobile App Lab (Practical)", time = "01:30 PM - 03:30 PM", classroom = "Lab 4", facultyName = "Prof. S. R. Rao", isLab = true),
                
                TimetableSlot(dayOfWeek = "Tuesday", subject = "Database Management Systems", time = "09:00 AM - 10:30 AM", classroom = "Room 204", facultyName = "Dr. Ramesh Verma"),
                TimetableSlot(dayOfWeek = "Tuesday", subject = "Software Engineering Practices", time = "11:00 AM - 12:30 PM", classroom = "Room 102", facultyName = "Prof. Mark Davis"),
                TimetableSlot(dayOfWeek = "Tuesday", subject = "Mini Project Mentoring", time = "02:00 PM - 03:30 PM", classroom = "Incubation Center", facultyName = "Dr. Ramesh Verma"),

                TimetableSlot(dayOfWeek = "Wednesday", subject = "Mobile Application Development", time = "09:00 AM - 10:30 AM", classroom = "Room 302", facultyName = "Prof. S. R. Rao"),
                TimetableSlot(dayOfWeek = "Wednesday", subject = "Machine Learning & Deep Learning", time = "11:00 AM - 12:30 PM", classroom = "LH 101", facultyName = "Dr. Linda Johnson"),

                TimetableSlot(dayOfWeek = "Thursday", subject = "Database Management Systems", time = "09:00 AM - 10:30 AM", classroom = "Room 204", facultyName = "Dr. Ramesh Verma"),
                TimetableSlot(dayOfWeek = "Thursday", subject = "Software Engineering Practices", time = "11:00 AM - 12:30 PM", classroom = "Room 102", facultyName = "Prof. Mark Davis"),
                TimetableSlot(dayOfWeek = "Thursday", subject = "DBMS Practical Lab", time = "01:30 PM - 03:30 PM", classroom = "Database Lab 2", facultyName = "Dr. Ramesh Verma", isLab = true),

                TimetableSlot(dayOfWeek = "Friday", subject = "Machine Learning & Deep Learning", time = "09:00 AM - 10:30 AM", classroom = "LH 101", facultyName = "Dr. Linda Johnson"),
                TimetableSlot(dayOfWeek = "Friday", subject = "Software Engineering Practices", time = "11:00 AM - 12:30 PM", classroom = "Room 102", facultyName = "Prof. Mark Davis")
            )
            for (slot in timetable) {
                appDao.insertTimetableSlot(slot)
            }

            // Insert Assignments
            val assignmentsList = listOf(
                Assignment(title = "Custom Jetpack Compose Layouts", subject = "Mobile Application Development", description = "Create a custom responsive Grid-based layout demonstrating edge-to-edge window insets handling, custom Material 3 components and proper gesture animations.", deadline = "2026-07-15", status = "Submitted", marksEarned = 95, maxMarks = 100, feedback = "Incredibly polished work! Excellent attention to responsiveness and edge-to-edge handling.", plagiarismScore = 4, submittedFile = "compose_layout_submission.zip"),
                Assignment(title = "CNN Training and Tuning", subject = "Machine Learning & Deep Learning", description = "Train a Convolutional Neural Network on CIFAR-10, tune hyper-parameters (learning rate, batch size, dropout), and plot accuracy-loss curves showing model optimization.", deadline = "2026-07-22", status = "Pending", marksEarned = 0, maxMarks = 100, feedback = "", plagiarismScore = 0, submittedFile = ""),
                Assignment(title = "Schema Normalization (1NF, 2NF, 3NF)", subject = "Database Management Systems", description = "Normalize a mock flat spreadsheet containing messy academic records into third normal form (3NF), defining appropriate primary, foreign and candidate keys.", deadline = "2026-07-02", status = "Graded", marksEarned = 88, maxMarks = 100, feedback = "Solid schema design. Be careful with partial dependencies on compound composite keys, review question 3B.", plagiarismScore = 12, submittedFile = "database_schemas_v2.pdf"),
                Assignment(title = "Software Requirements Specification (SRS)", subject = "Software Engineering Practices", description = "Author a complete, industry-standard IEEE-830 compliant SRS document for an automated student hospital management tracking system, outlining functional and non-functional requirements.", deadline = "2026-07-29", status = "Pending", marksEarned = 0, maxMarks = 100, feedback = "", plagiarismScore = 0, submittedFile = "")
            )
            for (assignment in assignmentsList) {
                appDao.insertAssignment(assignment)
            }

            // Insert Exam Results
            val results = listOf(
                ExamResult(examType = "Mid Semester", subject = "Mobile Application Development", marks = 47, maxMarks = 50, grade = "O", examDate = "2026-05-12", roomNumber = "Room 302", seatNumber = "A-24", hallTicketNumber = "HT-2026-0041"),
                ExamResult(examType = "Mid Semester", subject = "Machine Learning & Deep Learning", marks = 43, maxMarks = 50, grade = "A+", examDate = "2026-05-14", roomNumber = "LH 101", seatNumber = "B-12", hallTicketNumber = "HT-2026-0041"),
                ExamResult(examType = "Mid Semester", subject = "Database Management Systems", marks = 45, maxMarks = 50, grade = "O", examDate = "2026-05-16", roomNumber = "Room 204", seatNumber = "C-08", hallTicketNumber = "HT-2026-0041"),
                ExamResult(examType = "Semester End (Prev)", subject = "Computer Networks", marks = 85, maxMarks = 100, grade = "A+", examDate = "2025-11-20", roomNumber = "LH 202", seatNumber = "G-11", hallTicketNumber = "HT-2025-0089"),
                ExamResult(examType = "Semester End (Prev)", subject = "Design & Analysis of Algorithms", marks = 92, maxMarks = 100, grade = "O", examDate = "2025-11-22", roomNumber = "LH 202", seatNumber = "G-11", hallTicketNumber = "HT-2025-0089")
            )
            for (r in results) {
                appDao.insertExamResult(r)
            }

            // Insert Fee Records
            val fees = listOf(
                FeeRecord(title = "Academic Tuition Fee (Year 3)", totalAmount = 6500.0, dueAmount = 1500.0, status = "Partially Paid", dueDate = "2026-08-01", paymentHistoryJson = "[{\"date\":\"2026-01-10\",\"amount\":5000.0,\"method\":\"UPI/NetBanking\",\"txnId\":\"TXN99281211\"}]"),
                FeeRecord(title = "Hostel & Mess Charges (Sem 6)", totalAmount = 2200.0, dueAmount = 2200.0, status = "Pending", dueDate = "2026-07-25", paymentHistoryJson = "[]"),
                FeeRecord(title = "Examination Registration Fee", totalAmount = 150.0, dueAmount = 0.0, status = "Paid", dueDate = "2026-06-15", paymentHistoryJson = "[{\"date\":\"2026-06-10\",\"amount\":150.0,\"method\":\"Credit Card\",\"txnId\":\"TXN00293112\"}]"),
                FeeRecord(title = "Campus Amenities & Sports Fee", totalAmount = 300.0, dueAmount = 0.0, status = "Paid", dueDate = "2026-05-01", paymentHistoryJson = "[{\"date\":\"2026-04-28\",\"amount\":300.0,\"method\":\"UPI\",\"txnId\":\"TXN78821919\"}]")
            )
            for (f in fees) {
                appDao.insertFeeRecord(f)
            }

            // Insert Library Books
            val books = listOf(
                LibraryBook(title = "Clean Architecture: A Craftsman's Guide", author = "Robert C. Martin", isbn = "978-0134494166", category = "Software Engineering", status = "Borrowed", dueDate = "2026-07-20", fineAmount = 0.0),
                LibraryBook(title = "Hands-On Machine Learning with Scikit-Learn", author = "Aurélien Géron", isbn = "978-1492032649", category = "AI & ML", status = "Borrowed", dueDate = "2026-07-14", fineAmount = 2.5),
                LibraryBook(title = "Introduction to Algorithms (4th Ed)", author = "Cormen, Leiserson, Rivest", isbn = "978-0262046305", category = "Computer Science", status = "Available", dueDate = "", fineAmount = 0.0),
                LibraryBook(title = "Design Patterns: Elements of Reusable Object-Oriented Software", author = "Gamma, Helm, Johnson", isbn = "978-0201633610", category = "Software Design", status = "Reserved", dueDate = "2026-07-18", fineAmount = 0.0),
                LibraryBook(title = "Kotlin in Action (2nd Ed)", author = "Dmitry Jemerov", isbn = "978-1617293344", category = "Programming", status = "Available", dueDate = "", fineAmount = 0.0)
            )
            for (b in books) {
                appDao.insertLibraryBook(b)
            }

            // Insert Announcements
            val announcementsList = listOf(
                Announcement(title = "Mid-Semester Examination Time-Table Released", content = "The detailed exam schedule for all engineering departments (Semesters 4, 6, and 8) has been updated in the Academics Portal. Exams will commence from July 20th, 2026. Hall tickets can be downloaded beginning July 12th.", date = "2026-07-06", category = "Academic", authorRole = "Controller of Examinations"),
                Announcement(title = "Google Placement Drive Registration Open", content = "Google is hiring Software Engineer Interns and Associate Cloud Engineers. Students from CSE, ECE, and IT with a CGPA above 8.5 are eligible. Deadline for registration on the portal is July 15th, 2026.", date = "2026-07-05", category = "Placement", authorRole = "Training & Placement Officer"),
                Announcement(title = "Sparks 2026: Campus Cultural Fest Announced", content = "Get ready for Sparks 2026! Over 30 competitive technical and cultural events will be held between August 5th and 7th. Register on the Clubs and Events screen to get your entry tickets.", date = "2026-07-02", category = "Event", authorRole = "Cultural Committee Dean"),
                Announcement(title = "Important: Hostel Wi-Fi Maintenance Notice", content = "The core routers in boys hostels Satpura and Vindhya will undergo scheduled maintenance on July 9th from 12:00 AM to 04:00 AM. Expect temporary internet outages during this window.", date = "2026-07-01", category = "Notice", authorRole = "Systems Administrator")
            )
            for (a in announcementsList) {
                appDao.insertAnnouncement(a)
            }

            // Insert Support Tickets
            val tickets = listOf(
                SupportTicket(category = "Technical", subject = "Wi-Fi Authentication Error", description = "Unable to connect to 'CAMPUS-STUDENT' Wi-Fi in Vindhya Block B. It says authentication failed even though I am typing correct student portal credentials.", status = "Resolved", dateCreated = "2026-07-04", replyText = "We have cleared your active sessions in the radius server. Please reset your portal password and try authenticating again in 5 minutes."),
                SupportTicket(category = "Hostel", subject = "Water Leakage in Bathroom", description = "Room B-304 common bathroom toilet flush is continuously leaking. It wastes a lot of water and makes the floor muddy.", status = "In Progress", dateCreated = "2026-07-06", replyText = "Assigned plumber. Work scheduled for afternoon of July 7th."),
                SupportTicket(category = "Accounts", subject = "Scholarship Fee Adjustment Delay", description = "My State Merit scholarship was sanctioned on June 10th but it hasn't reflected as a deduction in my tuition fee due amount yet.", status = "Open", dateCreated = "2026-07-07", replyText = "")
            )
            for (t in tickets) {
                appDao.insertSupportTicket(t)
            }

            // Insert Club Events
            val clubEventsList = listOf(
                ClubEvent(clubName = "Coding Club", eventName = "CodeStorm 2026", description = "The ultimate 12-hour algorithmic coding challenge! Put your skills to the test against the brightest minds, solving complex problem sets under tight time constraints.", date = "2026-07-18", location = "Computer Center 1", registrationStatus = "Registered", ticketCode = "TICKET-CS-9902", certificateCode = "CERT-CS-PENDING"),
                ClubEvent(clubName = "AI & ML Club", eventName = "Large Language Models Bootcamp", description = "A hands-on coding workshop on fine-tuning HuggingFace models, understanding quantization, and deploying conversational agents using Gemini API.", date = "2026-07-25", location = "Seminar Hall 3", registrationStatus = "Not Registered", ticketCode = "", certificateCode = ""),
                ClubEvent(clubName = "Robotics Club", eventName = "Robo-Soccer Championship", description = "Design, assemble, and program an autonomous wheeled robot to compete in soccer shootouts against rival departments.", date = "2026-08-02", location = "Open Air Theatre", registrationStatus = "Not Registered", ticketCode = "", certificateCode = ""),
                ClubEvent(clubName = "Google Developer Groups", eventName = "Cloud Developer Day", description = "An immersive tech session on modern serverless backends, Firebase integration, and production-grade Android pipelines.", date = "2025-10-15", location = "Main Auditorium", registrationStatus = "Registered", ticketCode = "TICKET-CD-1102", certificateCode = "CERT-GDG-102941")
            )
            for (ce in clubEventsList) {
                appDao.insertClubEvent(ce)
            }

            // Insert Placement Jobs
            val jobs = listOf(
                PlacementJob(companyName = "Google", role = "Software Engineer Intern", packageInfo = "1.5 Lakhs/Month", eligibility = "B.Tech CSE/IT, CGPA > 8.5, No active backlogs", deadline = "2026-07-15", registrationStatus = "Registered", interviewDate = "2026-07-28"),
                PlacementJob(companyName = "Microsoft", role = "Associate Cloud Engineer", packageInfo = "18.5 LPA", eligibility = "B.Tech CSE/ECE/IT, CGPA > 8.0", deadline = "2026-07-20", registrationStatus = "Shortlisted", interviewDate = "2026-07-24"),
                PlacementJob(companyName = "Amazon", role = "Systems Analyst", packageInfo = "14.0 LPA", eligibility = "All Engineering streams, CGPA > 7.5", deadline = "2026-07-30", registrationStatus = "Not Registered", interviewDate = ""),
                PlacementJob(companyName = "Uber Technologies", role = "Backend Software Engineer", packageInfo = "26.0 LPA", eligibility = "B.Tech CSE/ECE, CGPA > 9.0", deadline = "2026-07-12", registrationStatus = "Not Registered", interviewDate = "")
            )
            for (j in jobs) {
                appDao.insertPlacementJob(j)
            }

            // Insert Hostel Info
            val messMenuStr = """
                {
                  "Monday": {"breakfast": "Idli Sambar, Coffee", "lunch": "Veg Thali, Rice, Daal, Roti", "dinner": "Jeera Rice, Paneer Masala"},
                  "Tuesday": {"breakfast": "Aloo Paratha, Curd", "lunch": "Curd Rice, Mix Veg Sabyi, Chapati", "dinner": "Fried Rice, Manchurian"},
                  "Wednesday": {"breakfast": "Poha, Tea", "lunch": "Egg Curry / Malai Kofta, Rice", "dinner": "Tandoori Roti, Daal Makhani"},
                  "Thursday": {"breakfast": "Masala Dosa, Chutney", "lunch": "Rajma Chawal, Roti, Salad", "dinner": "Khichdi, Papad, Pickle"},
                  "Friday": {"breakfast": "Bread Omelette / Jam, Tea", "lunch": "Chole Bhature, Lassi", "dinner": "Veg Biryani, Raita"}
                }
            """.trimIndent()
            
            val complaintsStr = """
                [
                  {"date":"2026-07-06", "complaint":"Water leakage in bathroom", "status":"In Progress"}
                ]
            """.trimIndent()

            val defaultHostel = HostelInfo(
                id = 1,
                hostelName = "Satpura Boys Hostel",
                roomNumber = "B-304",
                roomType = "Triple Occupancy (AC)",
                attendancePercentage = 94.2,
                messMenuJson = messMenuStr,
                complaintsJson = complaintsStr
            )
            appDao.insertHostelInfo(defaultHostel)
        }
    }
}
