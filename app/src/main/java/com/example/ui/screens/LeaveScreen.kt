package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.EventNote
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.LeaveRequest
import com.example.data.LeaveStatus
import com.example.data.LeaveType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    leavesState: UiState<List<LeaveRequest>>,
    onSaveLeave: (LeaveRequest) -> Unit,
    onUpdateStatus: (String, LeaveStatus) -> Unit,
    onDeleteLeave: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showSheet by remember { mutableStateOf(false) }
    var deletingLeave by remember { mutableStateOf<LeaveRequest?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Leave Applications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Apply for Leave")
            }
        }
    ) { innerPadding ->
        when (leavesState) {
            is UiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is UiState.Error -> Box(Modifier.padding(innerPadding).padding(16.dp)) { ErrorStateCard(leavesState.message) }
            is UiState.Success -> {
                val leaves = leavesState.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (leaves.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.EventNote,
                                title = "No leave requests",
                                subtitle = "Submit sick, casual, or family leave applications and track their approval status.",
                                primaryActionLabel = "Apply Leave",
                                onPrimaryAction = { showSheet = true }
                            )
                        }
                    } else {
                        items(leaves, key = { it.id }) { leave ->
                            val (bg, fg) = when (leave.parsedStatus) {
                                LeaveStatus.APPROVED -> StatusPresentBg to StatusPresent
                                LeaveStatus.PENDING -> StatusLateBg to StatusLate
                                LeaveStatus.REJECTED -> StatusAbsentBg to StatusAbsent
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(leave.parsedType.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        StatusPill(leave.parsedStatus.label, bg, fg)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "${SchoolDateUtils.formatDisplay(leave.fromDateKey)}  →  ${SchoolDateUtils.formatDisplay(leave.toDateKey)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(leave.reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(LeaveStatus.entries) { st ->
                                                FilterChip(
                                                    selected = leave.parsedStatus == st,
                                                    onClick = { onUpdateStatus(leave.id, st) },
                                                    label = { Text(st.label, style = MaterialTheme.typography.labelSmall) }
                                                )
                                            }
                                        }
                                        IconButton(onClick = { deletingLeave = leave }) {
                                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), Modifier.size(19.dp), tint = MaterialTheme.colorScheme.error)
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
        LeaveFormSheet(
            onDismiss = { showSheet = false },
            onSave = { onSaveLeave(it); showSheet = false }
        )
    }

    deletingLeave?.let { lv ->
        ConfirmDeleteDialog(
            title = "Delete leave request?",
            message = "Withdraw this ${lv.parsedType.label} application?",
            onConfirm = { onDeleteLeave(lv.id); deletingLeave = null },
            onDismiss = { deletingLeave = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeaveFormSheet(
    onDismiss: () -> Unit,
    onSave: (LeaveRequest) -> Unit
) {
    var leaveType by remember { mutableStateOf(LeaveType.SICK) }
    var fromDate by remember { mutableStateOf(SchoolDateUtils.offsetDaysKey(1)) }
    var toDate by remember { mutableStateOf(SchoolDateUtils.offsetDaysKey(1)) }
    var reason by remember { mutableStateOf("") }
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
            Text("Apply for Leave", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LeaveType.entries) { lt ->
                    FilterChip(selected = leaveType == lt, onClick = { leaveType = lt }, label = { Text(lt.label) })
                }
            }
            DatePickerField(label = "From Date", dateKey = fromDate, onDateSelected = { fromDate = it })
            DatePickerField(label = "To Date", dateKey = toDate, onDateSelected = { toDate = it })
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for Leave *") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    if (reason.isBlank()) {
                        error = "Please provide a reason for your leave application."
                    } else {
                        onSave(
                            LeaveRequest(
                                leaveType = leaveType.name,
                                fromDateKey = fromDate,
                                toDateKey = if (toDate < fromDate) fromDate else toDate,
                                reason = reason.trim(),
                                status = LeaveStatus.PENDING.name
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Submit Application") }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
