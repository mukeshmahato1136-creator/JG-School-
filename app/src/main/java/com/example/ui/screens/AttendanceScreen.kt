package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.ClassStudent
import com.example.data.SchoolDateUtils
import com.example.ui.UiState
import com.example.ui.components.AttendanceRingGauge
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusExcused
import com.example.ui.theme.StatusExcusedBg
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    defaultStudentName: String,
    defaultRollNumber: String,
    attendanceState: UiState<List<AttendanceRecord>>,
    studentsState: UiState<List<ClassStudent>>,
    onSaveAttendance: (AttendanceRecord) -> Unit,
    onQuickMark: (String, String, String, String, AttendanceStatus, String) -> Unit,
    onDeleteAttendance: (String) -> Unit,
    onSaveStudent: (ClassStudent) -> Unit,
    onDeleteStudent: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = My Logs, 1 = Class Roll Call
    var statusFilter by remember { mutableStateOf<AttendanceStatus?>(null) }
    var editingRecord by remember { mutableStateOf<AttendanceRecord?>(null) }
    var showAddAttendanceSheet by remember { mutableStateOf(false) }
    var deletingRecord by remember { mutableStateOf<AttendanceRecord?>(null) }

    var showAddStudentSheet by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<ClassStudent?>(null) }
    var deletingStudent by remember { mutableStateOf<ClassStudent?>(null) }
    var rollCallDate by remember { mutableStateOf(SchoolDateUtils.todayKey()) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingRecord = null
                        showAddAttendanceSheet = true
                    } else {
                        editingStudent = null
                        showAddStudentSheet = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("attendance_fab")
            ) {
                Icon(
                    imageVector = if (selectedTab == 0) Icons.Rounded.Add else Icons.Rounded.PersonAdd,
                    contentDescription = if (selectedTab == 0) "Log Attendance" else "Add Student"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Switcher
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("attendance_tab_logs")
                    ) {
                        Text("Attendance Log")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("attendance_tab_roster")
                    ) {
                        Text("Class Roll Call")
                    }
                }
            }

            if (selectedTab == 0) {
                when (attendanceState) {
                    is UiState.Loading -> item { LoadingBox() }
                    is UiState.Error -> item { ErrorStateCard(attendanceState.message) }
                    is UiState.Success -> {
                        val records = attendanceState.data
                        val presentCount = records.count { it.parsedStatus == AttendanceStatus.PRESENT }
                        val absentCount = records.count { it.parsedStatus == AttendanceStatus.ABSENT }
                        val lateCount = records.count { it.parsedStatus == AttendanceStatus.LATE }
                        val excusedCount = records.count { it.parsedStatus == AttendanceStatus.EXCUSED }
                        val pct = if (records.isEmpty()) 0 else {
                            ((presentCount + lateCount + excusedCount) * 100) / records.size
                        }

                        // Summary Ring Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    AttendanceRingGauge(percentage = pct, size = 112.dp, strokeWidth = 11.dp)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Overall Attendance",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            MiniCount("Present", presentCount, StatusPresent)
                                            MiniCount("Absent", absentCount, StatusAbsent)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            MiniCount("Late", lateCount, StatusLate)
                                            MiniCount("Excused", excusedCount, StatusExcused)
                                        }
                                    }
                                }
                            }
                        }

                        // Filter Chips
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = statusFilter == null,
                                        onClick = { statusFilter = null },
                                        label = { Text("All (${records.size})") }
                                    )
                                }
                                items(AttendanceStatus.entries) { st ->
                                    val count = records.count { it.parsedStatus == st }
                                    FilterChip(
                                        selected = statusFilter == st,
                                        onClick = { statusFilter = if (statusFilter == st) null else st },
                                        label = { Text("${st.label} ($count)") }
                                    )
                                }
                            }
                        }

                        val filtered = if (statusFilter == null) records else records.filter { it.parsedStatus == statusFilter }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.CheckCircle,
                                    title = if (records.isEmpty()) "No attendance records yet" else "No matching records",
                                    subtitle = "Tap + to mark daily attendance for any date and subject.",
                                    primaryActionLabel = "Mark Today",
                                    onPrimaryAction = {
                                        editingRecord = null
                                        showAddAttendanceSheet = true
                                    }
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { rec ->
                                AttendanceRecordCard(
                                    record = rec,
                                    onEdit = {
                                        editingRecord = rec
                                        showAddAttendanceSheet = true
                                    },
                                    onDelete = { deletingRecord = rec }
                                )
                            }
                        }
                    }
                }
            } else {
                // Class Roll Call / Student Roster
                item {
                    DatePickerField(
                        label = "Roll Call Date",
                        dateKey = rollCallDate,
                        onDateSelected = { rollCallDate = it }
                    )
                }

                when (studentsState) {
                    is UiState.Loading -> item { LoadingBox() }
                    is UiState.Error -> item { ErrorStateCard(studentsState.message) }
                    is UiState.Success -> {
                        val students = studentsState.data
                        val logs = (attendanceState as? UiState.Success)?.data.orEmpty()
                        if (students.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Groups,
                                    title = "No students in roster",
                                    subtitle = "Add students to take fast daily roll call right from this screen.",
                                    primaryActionLabel = "Add Student",
                                    onPrimaryAction = {
                                        editingStudent = null
                                        showAddStudentSheet = true
                                    }
                                )
                            }
                        } else {
                            items(students, key = { it.id }) { student ->
                                val todayStatus = logs.firstOrNull {
                                    it.dateKey == rollCallDate &&
                                        it.studentName.equals(student.name, ignoreCase = true)
                                }?.parsedStatus

                                ClassStudentRollCallCard(
                                    student = student,
                                    currentStatus = todayStatus,
                                    onMarkStatus = { st ->
                                        onQuickMark(student.name, student.rollNumber, rollCallDate, "Roll Call", st, "")
                                    },
                                    onEdit = {
                                        editingStudent = student
                                        showAddStudentSheet = true
                                    },
                                    onDelete = { deletingStudent = student }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddAttendanceSheet) {
        AttendanceFormSheet(
            initial = editingRecord,
            defaultName = defaultStudentName,
            defaultRoll = defaultRollNumber,
            onDismiss = { showAddAttendanceSheet = false },
            onSave = { rec ->
                onSaveAttendance(rec)
                showAddAttendanceSheet = false
            }
        )
    }

    if (showAddStudentSheet) {
        StudentFormSheet(
            initial = editingStudent,
            onDismiss = { showAddStudentSheet = false },
            onSave = { st ->
                onSaveStudent(st)
                showAddStudentSheet = false
            }
        )
    }

    deletingRecord?.let { rec ->
        ConfirmDeleteDialog(
            title = "Delete attendance record?",
            message = "Remove attendance log for ${rec.studentName} on ${SchoolDateUtils.formatDisplay(rec.dateKey)}?",
            onConfirm = {
                onDeleteAttendance(rec.id)
                deletingRecord = null
            },
            onDismiss = { deletingRecord = null }
        )
    }

    deletingStudent?.let { st ->
        ConfirmDeleteDialog(
            title = "Remove student?",
            message = "Remove ${st.name} (Roll ${st.rollNumber}) from the class roster?",
            onConfirm = {
                onDeleteStudent(st.id)
                deletingStudent = null
            },
            onDismiss = { deletingStudent = null }
        )
    }
}

@Composable
private fun MiniCount(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.width(86.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label: $count",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

private fun attendanceColors(status: AttendanceStatus): Pair<Color, Color> = when (status) {
    AttendanceStatus.PRESENT -> StatusPresentBg to StatusPresent
    AttendanceStatus.ABSENT -> StatusAbsentBg to StatusAbsent
    AttendanceStatus.LATE -> StatusLateBg to StatusLate
    AttendanceStatus.EXCUSED -> StatusExcusedBg to StatusExcused
}

@Composable
private fun AttendanceRecordCard(
    record: AttendanceRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val (bg, fg) = attendanceColors(record.parsedStatus)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = record.studentName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPill(
                        label = record.parsedStatus.label,
                        containerColor = bg,
                        contentColor = fg
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildString {
                        append(SchoolDateUtils.formatDisplay(record.dateKey))
                        if (record.subject.isNotBlank()) append(" • ${record.subject}")
                        if (record.rollNumber.isNotBlank()) append(" • Roll ${record.rollNumber}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (record.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = record.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit),
                    modifier = Modifier.size(19.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete),
                    modifier = Modifier.size(19.dp),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun ClassStudentRollCallCard(
    student: ClassStudent,
    currentStatus: AttendanceStatus?,
    onMarkStatus: (AttendanceStatus) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = student.rollNumber,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            student.studentClass.takeIf { it.isNotBlank() },
                            student.section.takeIf { it.isNotBlank() }
                        ).joinToString(" - ").ifBlank { "JG School" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AttendanceStatus.PRESENT to "P",
                    AttendanceStatus.ABSENT to "A",
                    AttendanceStatus.LATE to "L",
                    AttendanceStatus.EXCUSED to "E"
                ).forEach { (st, code) ->
                    val (bg, fg) = attendanceColors(st)
                    val selected = currentStatus == st
                    Surface(
                        onClick = { onMarkStatus(st) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) fg else bg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$code • ${st.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else fg,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendanceFormSheet(
    initial: AttendanceRecord?,
    defaultName: String,
    defaultRoll: String,
    onDismiss: () -> Unit,
    onSave: (AttendanceRecord) -> Unit
) {
    var name by remember { mutableStateOf(initial?.studentName ?: defaultName) }
    var roll by remember { mutableStateOf(initial?.rollNumber ?: defaultRoll) }
    var subject by remember { mutableStateOf(initial?.subject ?: "All Day") }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: SchoolDateUtils.todayKey()) }
    var status by remember { mutableStateOf(initial?.parsedStatus ?: AttendanceStatus.PRESENT) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Mark Attendance" else "Edit Attendance",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Student Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("Roll No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject / Session") },
                    singleLine = true,
                    modifier = Modifier.weight(1.5f)
                )
            }
            DatePickerField(label = "Date", dateKey = dateKey, onDateSelected = { dateKey = it })
            Text("Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AttendanceStatus.entries) { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) }
                    )
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note / Remark (optional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (name.isBlank()) {
                        error = "Please enter student name."
                    } else {
                        onSave(
                            AttendanceRecord(
                                id = initial?.id ?: "",
                                studentName = name.trim(),
                                rollNumber = roll.trim(),
                                dateKey = dateKey,
                                subject = subject.trim().ifBlank { "All Day" },
                                status = status.name,
                                note = note.trim()
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Attendance")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudentFormSheet(
    initial: ClassStudent?,
    onDismiss: () -> Unit,
    onSave: (ClassStudent) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var roll by remember { mutableStateOf(initial?.rollNumber ?: "") }
    var sClass by remember { mutableStateOf(initial?.studentClass ?: "Class 10") }
    var section by remember { mutableStateOf(initial?.section ?: "A") }
    var phone by remember { mutableStateOf(initial?.guardianPhone ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "Add Student to Roster" else "Edit Student",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Student Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = roll,
                onValueChange = { roll = it },
                label = { Text("Roll Number *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = sClass,
                    onValueChange = { sClass = it },
                    label = { Text("Class") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Section") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Parent / Guardian Phone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (name.isBlank() || roll.isBlank()) {
                        error = "Student name and roll number are required."
                    } else {
                        onSave(
                            ClassStudent(
                                id = initial?.id ?: "",
                                name = name.trim(),
                                rollNumber = roll.trim(),
                                studentClass = sClass.trim(),
                                section = section.trim(),
                                guardianPhone = phone.trim()
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Student")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
