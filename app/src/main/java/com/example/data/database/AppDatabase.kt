package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Student Profile
    @Query("SELECT * FROM student_profile LIMIT 1")
    fun getStudentProfile(): Flow<StudentProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentProfile(profile: StudentProfile)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY date DESC")
    fun getAttendanceRecords(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord)

    // Timetable
    @Query("SELECT * FROM timetable_slots")
    fun getTimetableSlots(): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlot(slot: TimetableSlot)

    // Assignments
    @Query("SELECT * FROM assignments ORDER BY deadline ASC")
    fun getAssignments(): Flow<List<Assignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment)

    @Update
    suspend fun updateAssignment(assignment: Assignment)

    // Exams
    @Query("SELECT * FROM exam_results")
    fun getExamResults(): Flow<List<ExamResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamResult(result: ExamResult)

    // Fees
    @Query("SELECT * FROM fees_records")
    fun getFeeRecords(): Flow<List<FeeRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeRecord(record: FeeRecord)

    @Update
    suspend fun updateFeeRecord(record: FeeRecord)

    // Library
    @Query("SELECT * FROM library_books")
    fun getLibraryBooks(): Flow<List<LibraryBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLibraryBook(book: LibraryBook)

    @Update
    suspend fun updateLibraryBook(book: LibraryBook)

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY date DESC")
    fun getAnnouncements(): Flow<List<Announcement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: Announcement)

    // Support Tickets
    @Query("SELECT * FROM support_tickets ORDER BY dateCreated DESC")
    fun getSupportTickets(): Flow<List<SupportTicket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicket)

    @Update
    suspend fun updateSupportTicket(ticket: SupportTicket)

    // Club Events
    @Query("SELECT * FROM club_events ORDER BY date ASC")
    fun getClubEvents(): Flow<List<ClubEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubEvent(event: ClubEvent)

    @Update
    suspend fun updateClubEvent(event: ClubEvent)

    // Placement
    @Query("SELECT * FROM placement_jobs")
    fun getPlacementJobs(): Flow<List<PlacementJob>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlacementJob(job: PlacementJob)

    @Update
    suspend fun updatePlacementJob(job: PlacementJob)

    // Hostel
    @Query("SELECT * FROM hostel_info WHERE id = 1 LIMIT 1")
    fun getHostelInfo(): Flow<HostelInfo?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHostelInfo(info: HostelInfo)

    @Update
    suspend fun updateHostelInfo(info: HostelInfo)
}

@Database(
    entities = [
        StudentProfile::class,
        AttendanceRecord::class,
        TimetableSlot::class,
        Assignment::class,
        ExamResult::class,
        FeeRecord::class,
        LibraryBook::class,
        Announcement::class,
        SupportTicket::class,
        ClubEvent::class,
        PlacementJob::class,
        HostelInfo::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
