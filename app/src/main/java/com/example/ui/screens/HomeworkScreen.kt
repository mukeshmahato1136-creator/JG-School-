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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HomeworkItem
import com.example.data.HomeworkPriority
import com.example.data.SchoolConstants
import com.example.data.SchoolDateUtils
import com.example.ui.UiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.subjectColor

@Composable
fun HomeworkScreen(
    homeworkState: UiState<List<HomeworkItem>>,
    onSaveHomework: (HomeworkItem) -> Unit,
    onToggleHomework: (HomeworkItem) -> Unit,
    onDeleteHomework: (String) -> Unit
) {
    var filterTab by remember { mutableIntStateOf(0) } // 0=All, 1=Pending, 2=Completed
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<HomeworkItem?>(null) }
    var deletingItem by remember { mutableStateOf<HomeworkItem?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingItem = null
                    showSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("homework_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Homework")
            }
        }
    ) { innerPadding ->
        when (homeworkState) {
            is UiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is UiState.Error -> Box(Modifier.padding(innerPadding).padding(16.dp)) {
                ErrorStateCard(homeworkState.message)
            }
            is UiState.Success -> {
                val allItems = homeworkState.data
                val pendingCount = allItems.count { !it.completed }
                val doneCount = allItems.count { it.completed }
                val subjects = remember(allItems) { allItems.map { it.subject }.distinct().sorted() }

                val filtered = allItems.filter { item ->
                    val statusOk = when (filterTab) {
                        1 -> !item.completed
                        2 -> item.completed
                        else -> true
                    }
                    val subjOk = selectedSubject == null || item.subject == selectedSubject
                    statusOk && subjOk
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Summary Strip
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Homework Diary",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$pendingCount pending • $doneCount completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                StatusPill(
                                    label = "${allItems.size} Total",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }

                    // Status filter chips
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = filterTab == 0,
                                    onClick = { filterTab = 0 },
                                    label = { Text("All (${allItems.size})") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterTab == 1,
                                    onClick = { filterTab = 1 },
                                    label = { Text("Pending ($pendingCount)") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = filterTab == 2,
                                    onClick = { filterTab = 2 },
                                    label = { Text("Done ($doneCount)") }
                                )
                            }
                            items(subjects) { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = if (selectedSubject == subj) null else subj },
                                    label = { Text(subj) }
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Assignment,
                                title = if (allItems.isEmpty()) "No homework assigned yet" else "No matching assignments",
                                subtitle = "Add homework tasks with subject tags, due dates, and priorities.",
                                primaryActionLabel = "Add Homework",
                                onPrimaryAction = {
                                    editingItem = null
                                    showSheet = true
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            HomeworkCard(
                                item = item,
                                onToggle = { onToggleHomework(item) },
                                onEdit = {
                                    editingItem = item
                                    showSheet = true
                                },
                                onDelete = { deletingItem = item }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        HomeworkFormSheet(
            initial = editingItem,
            onDismiss = { showSheet = false },
            onSave = { hw ->
                onSaveHomework(hw)
                showSheet = false
            }
        )
    }

    deletingItem?.let { item ->
        ConfirmDeleteDialog(
            title = "Delete homework?",
            message = "Delete \"${item.title}\" permanently?",
            onConfirm = {
                onDeleteHomework(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun HomeworkCard(
    item: HomeworkItem,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val sColor = subjectColor(item.subject)
    val isOverdue = !item.completed && item.dueDateKey < SchoolDateUtils.todayKey()
    val (prioBg, prioFg) = when (item.parsedPriority) {
        HomeworkPriority.HIGH -> StatusAbsentBg to StatusAbsent
        HomeworkPriority.MEDIUM -> StatusLateBg to StatusLate
        HomeworkPriority.LOW -> StatusPresentBg to StatusPresent
    }

    Surface(
        onClick = onEdit,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (item.completed) MaterialTheme.colorScheme.outline else sColor)
            )
            Checkbox(
                checked = item.completed,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("hw_check_${item.id}")
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        label = item.subject,
                        containerColor = sColor.copy(alpha = 0.12f),
                        contentColor = sColor
                    )
                    StatusPill(
                        label = if (isOverdue) "Overdue • ${SchoolDateUtils.formatShort(item.dueDateKey)}" else "Due ${SchoolDateUtils.formatShort(item.dueDateKey)}",
                        containerColor = if (isOverdue) StatusAbsentBg else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isOverdue) StatusAbsent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatusPill(
                        label = item.parsedPriority.label,
                        containerColor = prioBg,
                        contentColor = prioFg
                    )
                }
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeworkFormSheet(
    initial: HomeworkItem?,
    onDismiss: () -> Unit,
    onSave: (HomeworkItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: SchoolConstants.SUBJECTS.first()) }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var dueDateKey by remember { mutableStateOf(initial?.dueDateKey ?: SchoolDateUtils.offsetDaysKey(1)) }
    var priority by remember { mutableStateOf(initial?.parsedPriority ?: HomeworkPriority.MEDIUM) }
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
                text = if (initial == null) "Add Homework" else "Edit Homework",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Assignment Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Subject", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolConstants.SUBJECTS) { s ->
                    FilterChip(
                        selected = subject == s,
                        onClick = { subject = s },
                        label = { Text(s) }
                    )
                }
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Instructions / Details") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(label = "Due Date", dateKey = dueDateKey, onDateSelected = { dueDateKey = it })
            Text("Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeworkPriority.entries.forEach { p ->
                    FilterChip(
                        selected = priority == p,
                        onClick = { priority = p },
                        label = { Text(p.label) }
                    )
                }
            }
            if (error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (title.isBlank()) {
                        error = "Please enter an assignment title."
                    } else {
                        onSave(
                            HomeworkItem(
                                id = initial?.id ?: "",
                                title = title.trim(),
                                subject = subject,
                                description = description.trim(),
                                dueDateKey = dueDateKey,
                                priority = priority.name,
                                completed = initial?.completed ?: false
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Homework")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
