package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DayOfWeekKey
import com.example.data.SchoolConstants
import com.example.data.TimetableSlot
import com.example.ui.UiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingBox
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    timetableState: UiState<List<TimetableSlot>>,
    onSaveSlot: (TimetableSlot) -> Unit,
    onDeleteSlot: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedDay by remember { mutableStateOf(DayOfWeekKey.today()) }
    var editingSlot by remember { mutableStateOf<TimetableSlot?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var deletingSlot by remember { mutableStateOf<TimetableSlot?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Class Timetable", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSlot = null
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Period")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DayOfWeekKey.entries) { day ->
                    FilterChip(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        label = { Text(day.label) }
                    )
                }
            }

            when (timetableState) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> Box(Modifier.padding(16.dp)) { ErrorStateCard(timetableState.message) }
                is UiState.Success -> {
                    val daySlots = timetableState.data
                        .filter { it.parsedDay == selectedDay }
                        .sortedBy { it.periodNumber }

                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (daySlots.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Schedule,
                                    title = "No periods on ${selectedDay.fullName}",
                                    subtitle = "Tap + to add class periods, room numbers, and teachers.",
                                    primaryActionLabel = "Add Period",
                                    onPrimaryAction = {
                                        editingSlot = null
                                        showSheet = true
                                    }
                                )
                            }
                        } else {
                            items(daySlots, key = { it.id }) { slot ->
                                val sColor = subjectColor(slot.subject)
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
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = sColor.copy(alpha = 0.14f),
                                            modifier = Modifier.size(46.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "P${slot.periodNumber}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = sColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(42.dp)
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(sColor)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(slot.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = "${slot.startTime} – ${slot.endTime}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = listOfNotNull(
                                                    slot.teacherName.takeIf { it.isNotBlank() },
                                                    slot.room.takeIf { it.isNotBlank() }
                                                ).joinToString(" • ").ifBlank { "Regular classroom" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { editingSlot = slot; showSheet = true }) {
                                            Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { deletingSlot = slot }) {
                                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        TimetableFormSheet(
            initial = editingSlot,
            defaultDay = selectedDay,
            onDismiss = { showSheet = false },
            onSave = {
                onSaveSlot(it)
                showSheet = false
            }
        )
    }

    deletingSlot?.let { slot ->
        ConfirmDeleteDialog(
            title = "Remove period?",
            message = "Delete ${slot.subject} (P${slot.periodNumber}) on ${slot.parsedDay.fullName}?",
            onConfirm = { onDeleteSlot(slot.id); deletingSlot = null },
            onDismiss = { deletingSlot = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimetableFormSheet(
    initial: TimetableSlot?,
    defaultDay: DayOfWeekKey,
    onDismiss: () -> Unit,
    onSave: (TimetableSlot) -> Unit
) {
    var day by remember { mutableStateOf(initial?.parsedDay ?: defaultDay) }
    var periodText by remember { mutableStateOf((initial?.periodNumber ?: 1L).toString()) }
    var subject by remember { mutableStateOf(initial?.subject ?: SchoolConstants.SUBJECTS.first()) }
    var teacher by remember { mutableStateOf(initial?.teacherName ?: "") }
    var startTime by remember { mutableStateOf(initial?.startTime ?: "08:00 AM") }
    var endTime by remember { mutableStateOf(initial?.endTime ?: "08:45 AM") }
    var room by remember { mutableStateOf(initial?.room ?: "Room 204") }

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
            Text(if (initial == null) "Add Period" else "Edit Period", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DayOfWeekKey.entries) { d ->
                    FilterChip(selected = day == d, onClick = { day = d }, label = { Text(d.label) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolConstants.SUBJECTS) { s ->
                    FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = periodText, onValueChange = { periodText = it.filter(Char::isDigit).take(2) }, label = { Text("Period #") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, singleLine = true, modifier = Modifier.weight(1.4f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text("Start Time") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = endTime, onValueChange = { endTime = it }, label = { Text("End Time") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        TimetableSlot(
                            id = initial?.id ?: "",
                            dayOfWeek = day.name,
                            periodNumber = periodText.toLongOrNull()?.coerceIn(1L, 12L) ?: 1L,
                            subject = subject,
                            teacherName = teacher.trim(),
                            startTime = startTime.trim().ifBlank { "08:00 AM" },
                            endTime = endTime.trim().ifBlank { "08:45 AM" },
                            room = room.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Period") }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
