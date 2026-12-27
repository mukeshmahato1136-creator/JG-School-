package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.ClassStudent
import com.example.data.ExamResult
import com.example.data.FeeRecord
import com.example.data.FeeStatus
import com.example.data.HomeworkItem
import com.example.data.LeaveRequest
import com.example.data.LeaveStatus
import com.example.data.NoticeItem
import com.example.data.SchoolRepository
import com.example.data.TeacherContact
import com.example.data.TimetableSlot
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class SchoolViewModel(
    private val repository: SchoolRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.friendlyFirestoreMessage("Failed to load $label")))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile().toUiState("profile")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeAttendance()
            .map { list -> list.sortedByDescending { it.dateKey } }
            .toUiState("attendance")

    val studentsState: StateFlow<UiState<List<ClassStudent>>> =
        repository.observeStudents()
            .map { list -> list.sortedBy { it.rollNumber.padStart(5, '0') } }
            .toUiState("students")

    val homeworkState: StateFlow<UiState<List<HomeworkItem>>> =
        repository.observeHomework()
            .map { list -> list.sortedWith(compareBy<HomeworkItem> { it.completed }.thenBy { it.dueDateKey }) }
            .toUiState("homework")

    val noticesState: StateFlow<UiState<List<NoticeItem>>> =
        repository.observeNotices()
            .map { list -> list.sortedWith(compareByDescending<NoticeItem> { it.pinned }.thenByDescending { it.dateKey }) }
            .toUiState("notices")

    val timetableState: StateFlow<UiState<List<TimetableSlot>>> =
        repository.observeTimetable()
            .map { list -> list.sortedBy { it.periodNumber } }
            .toUiState("timetable")

    val examsState: StateFlow<UiState<List<ExamResult>>> =
        repository.observeExams()
            .map { list -> list.sortedWith(compareBy<ExamResult> { it.term }.thenBy { it.subject }) }
            .toUiState("exams")

    val feesState: StateFlow<UiState<List<FeeRecord>>> =
        repository.observeFees()
            .map { list -> list.sortedBy { it.dueDateKey } }
            .toUiState("fees")

    val leavesState: StateFlow<UiState<List<LeaveRequest>>> =
        repository.observeLeaves()
            .map { list -> list.sortedByDescending { it.fromDateKey } }
            .toUiState("leave requests")

    val teachersState: StateFlow<UiState<List<TeacherContact>>> =
        repository.observeTeachers()
            .map { list -> list.sortedBy { it.name } }
            .toUiState("faculty directory")

    private fun performAction(successMessage: String? = null, action: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = action()
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    if (successMessage != null) _events.tryEmit(successMessage)
                },
                onFailure = { error ->
                    _events.tryEmit(error.friendlyFirestoreMessage())
                }
            )
        }
    }

    // ---- Profile ----
    fun saveProfile(profile: UserProfile) =
        performAction("Profile updated") { repository.ensureAndSaveProfile(profile) }

    // ---- Attendance ----
    fun saveAttendance(record: AttendanceRecord) =
        performAction("Attendance saved") { repository.saveAttendance(record) }

    fun markQuickAttendance(
        studentName: String,
        rollNumber: String,
        dateKey: String,
        subject: String,
        status: AttendanceStatus,
        note: String = ""
    ) = performAction("Marked ${status.label} for $studentName") {
        repository.saveAttendance(
            AttendanceRecord(
                studentName = studentName,
                rollNumber = rollNumber,
                dateKey = dateKey,
                subject = subject.ifBlank { "All Day" },
                status = status.name,
                note = note
            )
        )
    }

    fun deleteAttendance(recordId: String) =
        performAction("Attendance entry deleted") { repository.deleteAttendance(recordId) }

    // ---- Roster Students ----
    fun saveStudent(student: ClassStudent) =
        performAction("Student saved to roster") { repository.saveStudent(student) }

    fun deleteStudent(studentId: String) =
        performAction("Student removed") { repository.deleteStudent(studentId) }

    // ---- Homework ----
    fun saveHomework(item: HomeworkItem) =
        performAction("Homework saved") { repository.saveHomework(item) }

    fun toggleHomework(item: HomeworkItem) =
        performAction(if (!item.completed) "Marked completed" else "Marked pending") {
            repository.toggleHomeworkCompleted(item.id, !item.completed)
        }

    fun deleteHomework(homeworkId: String) =
        performAction("Homework deleted") { repository.deleteHomework(homeworkId) }

    // ---- Notices ----
    fun saveNotice(notice: NoticeItem) =
        performAction("Notice published") { repository.saveNotice(notice) }

    fun toggleNoticePin(notice: NoticeItem) =
        performAction(if (!notice.pinned) "Notice pinned" else "Notice unpinned") {
            repository.updateNoticeFlags(notice.id, pinned = !notice.pinned)
        }

    fun markNoticeRead(notice: NoticeItem) {
        if (notice.read) return
        viewModelScope.launch {
            repository.updateNoticeFlags(notice.id, read = true)
        }
    }

    fun deleteNotice(noticeId: String) =
        performAction("Notice deleted") { repository.deleteNotice(noticeId) }

    // ---- Timetable ----
    fun saveTimetableSlot(slot: TimetableSlot) =
        performAction("Period saved") { repository.saveTimetableSlot(slot) }

    fun deleteTimetableSlot(slotId: String) =
        performAction("Period removed") { repository.deleteTimetableSlot(slotId) }

    // ---- Exams ----
    fun saveExamResult(exam: ExamResult) =
        performAction("Result saved") { repository.saveExamResult(exam) }

    fun deleteExamResult(examId: String) =
        performAction("Result deleted") { repository.deleteExamResult(examId) }

    // ---- Fees ----
    fun saveFeeRecord(fee: FeeRecord) =
        performAction("Fee record saved") { repository.saveFeeRecord(fee) }

    fun markFeePaid(fee: FeeRecord) {
        val receipt = fee.receiptNo.ifBlank { "JG-REC-${(1000..9999).random()}" }
        performAction("Fee marked Paid • Receipt $receipt") {
            repository.markFeePaid(fee.id, receipt)
        }
    }

    fun deleteFeeRecord(feeId: String) =
        performAction("Fee entry removed") { repository.deleteFeeRecord(feeId) }

    // ---- Leave Requests ----
    fun saveLeaveRequest(leave: LeaveRequest) =
        performAction("Leave request submitted") { repository.saveLeaveRequest(leave) }

    fun updateLeaveStatus(leaveId: String, status: LeaveStatus) =
        performAction("Leave marked ${status.label}") { repository.updateLeaveStatus(leaveId, status) }

    fun deleteLeaveRequest(leaveId: String) =
        performAction("Leave request deleted") { repository.deleteLeaveRequest(leaveId) }

    // ---- Faculty Directory ----
    fun saveTeacherContact(teacher: TeacherContact) =
        performAction("Contact saved") { repository.saveTeacherContact(teacher) }

    fun deleteTeacherContact(teacherId: String) =
        performAction("Contact removed") { repository.deleteTeacherContact(teacherId) }

    // ---- Sample Data Seeder ----
    fun loadSampleSchoolData() =
        performAction("Sample JG School data loaded!") {
            repository.loadSampleSchoolData(userDisplayName, userEmail)
        }

    private companion object {
        const val TAG = "SchoolVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
