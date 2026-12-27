package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ---- Enums (exact uppercase match with firestore.rules) ----

enum class AttendanceStatus(val label: String) {
    PRESENT("Present"),
    ABSENT("Absent"),
    LATE("Late"),
    EXCUSED("Excused");

    companion object {
        fun fromRaw(raw: String): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: PRESENT
    }
}

enum class HomeworkPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromRaw(raw: String): HomeworkPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class NoticeCategory(val label: String) {
    GENERAL("General"),
    ACADEMIC("Academic"),
    EXAM("Exam"),
    EVENT("Event"),
    HOLIDAY("Holiday");

    companion object {
        fun fromRaw(raw: String): NoticeCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class DayOfWeekKey(val label: String, val fullName: String) {
    MON("Mon", "Monday"),
    TUE("Tue", "Tuesday"),
    WED("Wed", "Wednesday"),
    THU("Thu", "Thursday"),
    FRI("Fri", "Friday"),
    SAT("Sat", "Saturday");

    companion object {
        fun fromRaw(raw: String): DayOfWeekKey =
            entries.firstOrNull { it.name == raw } ?: MON

        fun today(): DayOfWeekKey {
            return when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> MON
                Calendar.TUESDAY -> TUE
                Calendar.WEDNESDAY -> WED
                Calendar.THURSDAY -> THU
                Calendar.FRIDAY -> FRI
                Calendar.SATURDAY -> SAT
                else -> MON
            }
        }
    }
}

enum class FeeStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending"),
    OVERDUE("Overdue");

    companion object {
        fun fromRaw(raw: String): FeeStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class LeaveType(val label: String) {
    SICK("Sick Leave"),
    CASUAL("Casual Leave"),
    FAMILY("Family"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String): LeaveType =
            entries.firstOrNull { it.name == raw } ?: SICK
    }
}

enum class LeaveStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String): LeaveStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

// ---- Firestore Data Models ----
// Every model uses @Keep, @IgnoreExtraProperties, @DocumentId (never written in map payloads),
// default values for all fields, nullable @ServerTimestamp, and zero `is`-prefixed Boolean fields.

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val studentClass: String = "Class 10",
    val section: String = "A",
    val rollNumber: String = "14",
    val house: String = "Blue House",
    val admissionNo: String = "",
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val rollNumber: String = "",
    val dateKey: String = "",
    val subject: String = "",
    val status: String = AttendanceStatus.PRESENT.name,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ClassStudent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val studentClass: String = "",
    val section: String = "",
    val guardianPhone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeworkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val description: String = "",
    val dueDateKey: String = "",
    val priority: String = HomeworkPriority.MEDIUM.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedPriority: HomeworkPriority get() = HomeworkPriority.fromRaw(priority)
}

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NoticeCategory.GENERAL.name,
    val author: String = "",
    val dateKey: String = "",
    val pinned: Boolean = false,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCategory: NoticeCategory get() = NoticeCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class TimetableSlot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayOfWeek: String = DayOfWeekKey.MON.name,
    val periodNumber: Long = 1L,
    val subject: String = "",
    val teacherName: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val room: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedDay: DayOfWeekKey get() = DayOfWeekKey.fromRaw(dayOfWeek)
}

@Keep
@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val term: String = "Mid Term",
    val subject: String = "",
    val marksObtained: Long = 0L,
    val maxMarks: Long = 100L,
    val grade: String = "A",
    val remark: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val percentage: Int get() = if (maxMarks > 0L) ((marksObtained * 100L) / maxMarks).toInt() else 0
}

@Keep
@IgnoreExtraProperties
data class FeeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val term: String = "",
    val amountInr: Long = 0L,
    val dueDateKey: String = "",
    val status: String = FeeStatus.PENDING.name,
    val receiptNo: String = "",
    val paidDateKey: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: FeeStatus get() = FeeStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class LeaveRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val leaveType: String = LeaveType.SICK.name,
    val fromDateKey: String = "",
    val toDateKey: String = "",
    val reason: String = "",
    val status: String = LeaveStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedType: LeaveType get() = LeaveType.fromRaw(leaveType)
    val parsedStatus: LeaveStatus get() = LeaveStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class TeacherContact(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val role: String = "",
    val subject: String = "",
    val department: String = "",
    val phone: String = "",
    val room: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// ---- Shared Constants & Date Helpers ----

object SchoolConstants {
    val SUBJECTS = listOf(
        "Mathematics",
        "Science",
        "English",
        "Hindi",
        "Social Studies",
        "Computer Science",
        "Sanskrit",
        "Physical Education"
    )

    val EXAM_TERMS = listOf(
        "Unit Test 1",
        "Mid Term",
        "Unit Test 2",
        "Final Term"
    )

    val HOUSES = listOf("Blue House", "Red House", "Green House", "Yellow House")

    fun computeGrade(obtained: Long, max: Long): String {
        if (max <= 0L) return "N/A"
        val pct = (obtained * 100.0) / max
        return when {
            pct >= 91 -> "A+"
            pct >= 81 -> "A"
            pct >= 71 -> "B+"
            pct >= 61 -> "B"
            pct >= 51 -> "C+"
            pct >= 41 -> "C"
            pct >= 33 -> "D"
            else -> "E"
        }
    }
}

object SchoolDateUtils {
    private fun keyFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun displayFormat() = SimpleDateFormat("dd MMM yyyy", Locale.US)
    private fun shortDisplayFormat() = SimpleDateFormat("dd MMM", Locale.US)

    fun todayKey(): String = keyFormat().format(Date())

    fun offsetDaysKey(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return keyFormat().format(cal.time)
    }

    fun fromMillis(millis: Long): String = keyFormat().format(Date(millis))

    fun formatDisplay(dateKey: String): String {
        return try {
            val parsed = keyFormat().parse(dateKey) ?: return dateKey
            displayFormat().format(parsed)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatShort(dateKey: String): String {
        val today = todayKey()
        val tomorrow = offsetDaysKey(1)
        val yesterday = offsetDaysKey(-1)
        return when (dateKey) {
            today -> "Today"
            tomorrow -> "Tomorrow"
            yesterday -> "Yesterday"
            else -> try {
                val parsed = keyFormat().parse(dateKey) ?: return dateKey
                shortDisplayFormat().format(parsed)
            } catch (_: Exception) {
                dateKey
            }
        }
    }

    fun isValidDateKey(value: String): Boolean =
        Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(value)
}

fun formatInr(amount: Long): String {
    val s = amount.toString()
    if (s.length <= 3) return "₹$s"
    val lastThree = s.takeLast(3)
    var rest = s.dropLast(3)
    val parts = mutableListOf<String>()
    while (rest.length > 2) {
        parts.add(0, rest.takeLast(2))
        rest = rest.dropLast(2)
    }
    if (rest.isNotEmpty()) parts.add(0, rest)
    return "₹${parts.joinToString(",")},$lastThree"
}
