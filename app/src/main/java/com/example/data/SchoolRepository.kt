package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SchoolRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing JG School data.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> observeCollection(
        collectionName: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$collectionName"
        emitAll(
            userDoc(uid).collection(collectionName)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // ---- Real-time Observation Streams ----

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAttendance(): Flow<List<AttendanceRecord>> =
        observeCollection("attendance", AttendanceRecord::class.java)

    fun observeStudents(): Flow<List<ClassStudent>> =
        observeCollection("students", ClassStudent::class.java)

    fun observeHomework(): Flow<List<HomeworkItem>> =
        observeCollection("homework", HomeworkItem::class.java)

    fun observeNotices(): Flow<List<NoticeItem>> =
        observeCollection("notices", NoticeItem::class.java)

    fun observeTimetable(): Flow<List<TimetableSlot>> =
        observeCollection("timetable", TimetableSlot::class.java)

    fun observeExams(): Flow<List<ExamResult>> =
        observeCollection("exams", ExamResult::class.java)

    fun observeFees(): Flow<List<FeeRecord>> =
        observeCollection("fees", FeeRecord::class.java)

    fun observeLeaves(): Flow<List<LeaveRequest>> =
        observeCollection("leaves", LeaveRequest::class.java)

    fun observeTeachers(): Flow<List<TeacherContact>> =
        observeCollection("teachers", TeacherContact::class.java)

    // ---- Helper Wrapper for Mutations ----

    private suspend fun runMutation(
        operationType: OperationType,
        pathProvider: (String) -> String,
        block: suspend (uid: String) -> Unit
    ): Result<Unit> {
        val currentUid = auth.currentUser?.uid
        var path = pathProvider(currentUid ?: "unauthenticated")
        return try {
            val uid = requireUserId()
            path = pathProvider(uid)
            block(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operationType, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun nonNullMap(vararg pairs: Pair<String, Any?>): Map<String, Any> =
        mapOf(*pairs).filterValues { it != null } as Map<String, Any>

    // ---- Profile Mutations ----

    suspend fun ensureAndSaveProfile(profile: UserProfile): Result<Unit> =
        runMutation(OperationType.WRITE, { "users/$it" }) { uid ->
            val ref = userDoc(uid)
            val snap = ref.get().await()
            val name = profile.displayName.trim().ifBlank { "Student" }.take(80)
            if (snap.exists()) {
                val updates = nonNullMap(
                    "displayName" to name,
                    "email" to profile.email.trim().take(160),
                    "studentClass" to profile.studentClass.trim().take(30),
                    "section" to profile.section.trim().take(15),
                    "rollNumber" to profile.rollNumber.trim().take(20),
                    "house" to profile.house.trim().take(40),
                    "admissionNo" to profile.admissionNo.trim().take(40),
                    "phone" to profile.phone.trim().take(25),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updates).await()
            } else {
                val data = nonNullMap(
                    "userId" to uid,
                    "displayName" to name,
                    "email" to profile.email.trim().take(160),
                    "studentClass" to profile.studentClass.trim().take(30),
                    "section" to profile.section.trim().take(15),
                    "rollNumber" to profile.rollNumber.trim().take(20),
                    "house" to profile.house.trim().take(40),
                    "admissionNo" to profile.admissionNo.trim().take(40),
                    "phone" to profile.phone.trim().take(25),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(data).await()
            }
        }

    // ---- Attendance CRUD ----

    suspend fun saveAttendance(record: AttendanceRecord): Result<Unit> {
        val isCreate = record.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/attendance/${record.id.ifBlank { "new" }}" }) { uid ->
            val studentName = record.studentName.trim().take(80)
            require(studentName.isNotEmpty()) { "Student name is required." }
            require(SchoolDateUtils.isValidDateKey(record.dateKey)) { "Valid date is required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("attendance").document()
            } else {
                userDoc(uid).collection("attendance").document(record.id)
            }
            val common = nonNullMap(
                "studentName" to studentName,
                "rollNumber" to record.rollNumber.trim().take(20),
                "dateKey" to record.dateKey,
                "subject" to record.subject.trim().take(60),
                "status" to AttendanceStatus.fromRaw(record.status).name,
                "note" to record.note.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun deleteAttendance(recordId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/attendance/$recordId" }) { uid ->
            require(recordId.isNotBlank())
            userDoc(uid).collection("attendance").document(recordId).delete().await()
        }

    // ---- Class Students CRUD ----

    suspend fun saveStudent(student: ClassStudent): Result<Unit> {
        val isCreate = student.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/students/${student.id.ifBlank { "new" }}" }) { uid ->
            val name = student.name.trim().take(80)
            val roll = student.rollNumber.trim().take(20)
            require(name.isNotEmpty() && roll.isNotEmpty()) { "Student name and roll number are required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("students").document()
            } else {
                userDoc(uid).collection("students").document(student.id)
            }
            val common = nonNullMap(
                "name" to name,
                "rollNumber" to roll,
                "studentClass" to student.studentClass.trim().take(30),
                "section" to student.section.trim().take(15),
                "guardianPhone" to student.guardianPhone.trim().take(25),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun deleteStudent(studentId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/students/$studentId" }) { uid ->
            require(studentId.isNotBlank())
            userDoc(uid).collection("students").document(studentId).delete().await()
        }

    // ---- Homework CRUD ----

    suspend fun saveHomework(item: HomeworkItem): Result<Unit> {
        val isCreate = item.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/homework/${item.id.ifBlank { "new" }}" }) { uid ->
            val title = item.title.trim().take(120)
            val subject = item.subject.trim().take(60)
            require(title.isNotEmpty() && subject.isNotEmpty()) { "Title and subject are required." }
            require(SchoolDateUtils.isValidDateKey(item.dueDateKey)) { "Valid due date is required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("homework").document()
            } else {
                userDoc(uid).collection("homework").document(item.id)
            }
            val common = nonNullMap(
                "title" to title,
                "subject" to subject,
                "description" to item.description.trim().take(1000),
                "dueDateKey" to item.dueDateKey,
                "priority" to HomeworkPriority.fromRaw(item.priority).name,
                "completed" to item.completed,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun toggleHomeworkCompleted(homeworkId: String, completed: Boolean): Result<Unit> =
        runMutation(OperationType.UPDATE, { "users/$it/homework/$homeworkId" }) { uid ->
            require(homeworkId.isNotBlank())
            userDoc(uid).collection("homework").document(homeworkId).update(
                mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun deleteHomework(homeworkId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/homework/$homeworkId" }) { uid ->
            require(homeworkId.isNotBlank())
            userDoc(uid).collection("homework").document(homeworkId).delete().await()
        }

    // ---- Notices CRUD ----

    suspend fun saveNotice(notice: NoticeItem): Result<Unit> {
        val isCreate = notice.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/notices/${notice.id.ifBlank { "new" }}" }) { uid ->
            val title = notice.title.trim().take(140)
            val body = notice.body.trim().take(2000)
            val author = notice.author.trim().ifBlank { "Principal Office" }.take(80)
            require(title.isNotEmpty() && body.isNotEmpty()) { "Title and notice message are required." }
            require(SchoolDateUtils.isValidDateKey(notice.dateKey)) { "Valid date is required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("notices").document()
            } else {
                userDoc(uid).collection("notices").document(notice.id)
            }
            val common = nonNullMap(
                "title" to title,
                "body" to body,
                "category" to NoticeCategory.fromRaw(notice.category).name,
                "author" to author,
                "dateKey" to notice.dateKey,
                "pinned" to notice.pinned,
                "read" to notice.read,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun updateNoticeFlags(noticeId: String, pinned: Boolean? = null, read: Boolean? = null): Result<Unit> =
        runMutation(OperationType.UPDATE, { "users/$it/notices/$noticeId" }) { uid ->
            require(noticeId.isNotBlank())
            val map = nonNullMap(
                "pinned" to pinned,
                "read" to read,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("notices").document(noticeId).update(map).await()
        }

    suspend fun deleteNotice(noticeId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/notices/$noticeId" }) { uid ->
            require(noticeId.isNotBlank())
            userDoc(uid).collection("notices").document(noticeId).delete().await()
        }

    // ---- Timetable CRUD ----

    suspend fun saveTimetableSlot(slot: TimetableSlot): Result<Unit> {
        val isCreate = slot.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/timetable/${slot.id.ifBlank { "new" }}" }) { uid ->
            val subject = slot.subject.trim().take(60)
            val start = slot.startTime.trim().take(20)
            val end = slot.endTime.trim().take(20)
            require(subject.isNotEmpty() && start.isNotEmpty() && end.isNotEmpty()) {
                "Subject and class timing are required."
            }
            val period = slot.periodNumber.coerceIn(1L, 12L)
            val ref = if (isCreate) {
                userDoc(uid).collection("timetable").document()
            } else {
                userDoc(uid).collection("timetable").document(slot.id)
            }
            val common = nonNullMap(
                "dayOfWeek" to DayOfWeekKey.fromRaw(slot.dayOfWeek).name,
                "periodNumber" to period,
                "subject" to subject,
                "teacherName" to slot.teacherName.trim().take(80),
                "startTime" to start,
                "endTime" to end,
                "room" to slot.room.trim().take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun deleteTimetableSlot(slotId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/timetable/$slotId" }) { uid ->
            require(slotId.isNotBlank())
            userDoc(uid).collection("timetable").document(slotId).delete().await()
        }

    // ---- Exam Results CRUD ----

    suspend fun saveExamResult(exam: ExamResult): Result<Unit> {
        val isCreate = exam.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/exams/${exam.id.ifBlank { "new" }}" }) { uid ->
            val term = exam.term.trim().take(50)
            val subject = exam.subject.trim().take(60)
            require(term.isNotEmpty() && subject.isNotEmpty()) { "Term and subject are required." }
            val maxMarks = exam.maxMarks.coerceIn(1L, 1000L)
            val obtained = exam.marksObtained.coerceIn(0L, maxMarks)
            val grade = SchoolConstants.computeGrade(obtained, maxMarks)
            val ref = if (isCreate) {
                userDoc(uid).collection("exams").document()
            } else {
                userDoc(uid).collection("exams").document(exam.id)
            }
            val common = nonNullMap(
                "term" to term,
                "subject" to subject,
                "marksObtained" to obtained,
                "maxMarks" to maxMarks,
                "grade" to grade,
                "remark" to exam.remark.trim().take(240),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun deleteExamResult(examId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/exams/$examId" }) { uid ->
            require(examId.isNotBlank())
            userDoc(uid).collection("exams").document(examId).delete().await()
        }

    // ---- Fee Records CRUD ----

    suspend fun saveFeeRecord(fee: FeeRecord): Result<Unit> {
        val isCreate = fee.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/fees/${fee.id.ifBlank { "new" }}" }) { uid ->
            val title = fee.title.trim().take(100)
            val term = fee.term.trim().take(50)
            require(title.isNotEmpty() && term.isNotEmpty()) { "Fee title and term are required." }
            require(fee.amountInr in 1L..10_000_000L) { "Amount must be greater than ₹0." }
            require(SchoolDateUtils.isValidDateKey(fee.dueDateKey)) { "Valid due date is required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("fees").document()
            } else {
                userDoc(uid).collection("fees").document(fee.id)
            }
            val paidDate = fee.paidDateKey?.takeIf { SchoolDateUtils.isValidDateKey(it) }
            val common = nonNullMap(
                "title" to title,
                "term" to term,
                "amountInr" to fee.amountInr,
                "dueDateKey" to fee.dueDateKey,
                "status" to FeeStatus.fromRaw(fee.status).name,
                "receiptNo" to fee.receiptNo.trim().take(50),
                "paidDateKey" to paidDate,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun markFeePaid(feeId: String, receiptNo: String): Result<Unit> =
        runMutation(OperationType.UPDATE, { "users/$it/fees/$feeId" }) { uid ->
            require(feeId.isNotBlank())
            userDoc(uid).collection("fees").document(feeId).update(
                mapOf(
                    "status" to FeeStatus.PAID.name,
                    "receiptNo" to receiptNo.trim().take(50),
                    "paidDateKey" to SchoolDateUtils.todayKey(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

    suspend fun deleteFeeRecord(feeId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/fees/$feeId" }) { uid ->
            require(feeId.isNotBlank())
            userDoc(uid).collection("fees").document(feeId).delete().await()
        }

    // ---- Leave Requests CRUD ----

    suspend fun saveLeaveRequest(leave: LeaveRequest): Result<Unit> {
        val isCreate = leave.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/leaves/${leave.id.ifBlank { "new" }}" }) { uid ->
            val reason = leave.reason.trim().take(600)
            require(reason.isNotEmpty()) { "Please enter a reason for leave." }
            require(SchoolDateUtils.isValidDateKey(leave.fromDateKey) && SchoolDateUtils.isValidDateKey(leave.toDateKey)) {
                "Valid from and to dates are required."
            }
            val ref = if (isCreate) {
                userDoc(uid).collection("leaves").document()
            } else {
                userDoc(uid).collection("leaves").document(leave.id)
            }
            val common = nonNullMap(
                "leaveType" to LeaveType.fromRaw(leave.leaveType).name,
                "fromDateKey" to leave.fromDateKey,
                "toDateKey" to leave.toDateKey,
                "reason" to reason,
                "status" to LeaveStatus.fromRaw(leave.status).name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun updateLeaveStatus(leaveId: String, status: LeaveStatus): Result<Unit> =
        runMutation(OperationType.UPDATE, { "users/$it/leaves/$leaveId" }) { uid ->
            require(leaveId.isNotBlank())
            userDoc(uid).collection("leaves").document(leaveId).update(
                mapOf("status" to status.name, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }

    suspend fun deleteLeaveRequest(leaveId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/leaves/$leaveId" }) { uid ->
            require(leaveId.isNotBlank())
            userDoc(uid).collection("leaves").document(leaveId).delete().await()
        }

    // ---- Teacher Contacts CRUD ----

    suspend fun saveTeacherContact(teacher: TeacherContact): Result<Unit> {
        val isCreate = teacher.id.isBlank()
        val op = if (isCreate) OperationType.CREATE else OperationType.UPDATE
        return runMutation(op, { "users/$it/teachers/${teacher.id.ifBlank { "new" }}" }) { uid ->
            val name = teacher.name.trim().take(80)
            val role = teacher.role.trim().take(60)
            require(name.isNotEmpty() && role.isNotEmpty()) { "Name and role are required." }
            val ref = if (isCreate) {
                userDoc(uid).collection("teachers").document()
            } else {
                userDoc(uid).collection("teachers").document(teacher.id)
            }
            val common = nonNullMap(
                "name" to name,
                "role" to role,
                "subject" to teacher.subject.trim().take(60),
                "department" to teacher.department.trim().take(60),
                "phone" to teacher.phone.trim().take(25),
                "room" to teacher.room.trim().take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isCreate) {
                ref.set(common + mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
            } else {
                ref.update(common).await()
            }
        }
    }

    suspend fun deleteTeacherContact(teacherId: String): Result<Unit> =
        runMutation(OperationType.DELETE, { "users/$it/teachers/$teacherId" }) { uid ->
            require(teacherId.isNotBlank())
            userDoc(uid).collection("teachers").document(teacherId).delete().await()
        }

    // ---- One-Tap Sample School Data Seeder ----

    suspend fun loadSampleSchoolData(defaultStudentName: String, email: String): Result<Unit> =
        runMutation(OperationType.WRITE, { "users/$it/batch_seed" }) { uid ->
            val batch = db.batch()
            val userRef = userDoc(uid)
            val now = FieldValue.serverTimestamp()

            val studentName = defaultStudentName.ifBlank { "Aarav Sharma" }.take(80)

            // Seed realistic roster students
            SampleSchoolData.students.forEachIndexed { idx, s ->
                val ref = userRef.collection("students").document("sample_st_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "name" to s.name,
                    "rollNumber" to s.rollNumber,
                    "studentClass" to s.studentClass,
                    "section" to s.section,
                    "guardianPhone" to s.guardianPhone,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed attendance records
            SampleSchoolData.attendance(studentName).forEachIndexed { idx, a ->
                val ref = userRef.collection("attendance").document("sample_att_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "studentName" to a.studentName,
                    "rollNumber" to a.rollNumber,
                    "dateKey" to a.dateKey,
                    "subject" to a.subject,
                    "status" to a.status,
                    "note" to a.note,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed homework assignments
            SampleSchoolData.homework().forEachIndexed { idx, h ->
                val ref = userRef.collection("homework").document("sample_hw_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "title" to h.title,
                    "subject" to h.subject,
                    "description" to h.description,
                    "dueDateKey" to h.dueDateKey,
                    "priority" to h.priority,
                    "completed" to h.completed,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed notices
            SampleSchoolData.notices().forEachIndexed { idx, n ->
                val ref = userRef.collection("notices").document("sample_nt_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "title" to n.title,
                    "body" to n.body,
                    "category" to n.category,
                    "author" to n.author,
                    "dateKey" to n.dateKey,
                    "pinned" to n.pinned,
                    "read" to n.read,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed timetable slots
            SampleSchoolData.timetable().forEachIndexed { idx, t ->
                val ref = userRef.collection("timetable").document("sample_tt_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "dayOfWeek" to t.dayOfWeek,
                    "periodNumber" to t.periodNumber,
                    "subject" to t.subject,
                    "teacherName" to t.teacherName,
                    "startTime" to t.startTime,
                    "endTime" to t.endTime,
                    "room" to t.room,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed exam results
            SampleSchoolData.exams().forEachIndexed { idx, e ->
                val ref = userRef.collection("exams").document("sample_ex_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "term" to e.term,
                    "subject" to e.subject,
                    "marksObtained" to e.marksObtained,
                    "maxMarks" to e.maxMarks,
                    "grade" to e.grade,
                    "remark" to e.remark,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed fee records
            SampleSchoolData.fees().forEachIndexed { idx, f ->
                val ref = userRef.collection("fees").document("sample_fee_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "title" to f.title,
                    "term" to f.term,
                    "amountInr" to f.amountInr,
                    "dueDateKey" to f.dueDateKey,
                    "status" to f.status,
                    "receiptNo" to f.receiptNo,
                    "paidDateKey" to f.paidDateKey,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed leave requests
            SampleSchoolData.leaves().forEachIndexed { idx, l ->
                val ref = userRef.collection("leaves").document("sample_lv_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "leaveType" to l.leaveType,
                    "fromDateKey" to l.fromDateKey,
                    "toDateKey" to l.toDateKey,
                    "reason" to l.reason,
                    "status" to l.status,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            // Seed faculty directory
            SampleSchoolData.teachers().forEachIndexed { idx, tr ->
                val ref = userRef.collection("teachers").document("sample_tr_${idx + 1}")
                batch.set(ref, nonNullMap(
                    "userId" to uid,
                    "name" to tr.name,
                    "role" to tr.role,
                    "subject" to tr.subject,
                    "department" to tr.department,
                    "phone" to tr.phone,
                    "room" to tr.room,
                    "createdAt" to now,
                    "updatedAt" to now
                ))
            }

            batch.commit().await()

            // Save initial profile separately if missing
            val existingProfile = userRef.get().await()
            if (!existingProfile.exists()) {
                userRef.set(nonNullMap(
                    "userId" to uid,
                    "displayName" to studentName,
                    "email" to email.take(160),
                    "studentClass" to "Class 10",
                    "section" to "A",
                    "rollNumber" to "14",
                    "house" to "Blue House",
                    "admissionNo" to "JG-2026-104",
                    "phone" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )).await()
            }
        }
}
