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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FeeRecord
import com.example.data.FeeStatus
import com.example.data.SchoolDateUtils
import com.example.data.formatInr
import com.example.ui.UiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeesScreen(
    feesState: UiState<List<FeeRecord>>,
    onSaveFee: (FeeRecord) -> Unit,
    onMarkPaid: (FeeRecord) -> Unit,
    onDeleteFee: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showAddSheet by remember { mutableStateOf(false) }
    var deletingFee by remember { mutableStateOf<FeeRecord?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Fees & Receipts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Fee Entry")
            }
        }
    ) { innerPadding ->
        when (feesState) {
            is UiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is UiState.Error -> Box(Modifier.padding(innerPadding).padding(16.dp)) { ErrorStateCard(feesState.message) }
            is UiState.Success -> {
                val fees = feesState.data
                val totalPaid = fees.filter { it.parsedStatus == FeeStatus.PAID }.sumOf { it.amountInr }
                val totalDue = fees.filter { it.parsedStatus != FeeStatus.PAID }.sumOf { it.amountInr }

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Brush.linearGradient(listOf(NavyPrimary, NavyDark)))
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Pending Dues", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFDE68A))
                                    Text(formatInr(totalDue), style = MaterialTheme.typography.headlineLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Paid", style = MaterialTheme.typography.labelMedium, color = Color(0xFF6EE7B7))
                                    Text(formatInr(totalPaid), style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (fees.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                title = "No fee entries yet",
                                subtitle = "Add tuition, transport, or lab fee installments to track dues and receipts.",
                                primaryActionLabel = "Add Fee",
                                onPrimaryAction = { showAddSheet = true }
                            )
                        }
                    } else {
                        items(fees, key = { it.id }) { fee ->
                            val (bg, fg) = when (fee.parsedStatus) {
                                FeeStatus.PAID -> StatusPresentBg to StatusPresent
                                FeeStatus.PENDING -> StatusLateBg to StatusLate
                                FeeStatus.OVERDUE -> StatusAbsentBg to StatusAbsent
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
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(fee.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(fee.term, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        StatusPill(fee.parsedStatus.label, bg, fg)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(formatInr(fee.amountInr), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = if (fee.parsedStatus == FeeStatus.PAID && !fee.paidDateKey.isNullOrBlank())
                                                    "Paid ${SchoolDateUtils.formatDisplay(fee.paidDateKey)} • ${fee.receiptNo}"
                                                else "Due ${SchoolDateUtils.formatDisplay(fee.dueDateKey)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { deletingFee = fee }) {
                                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    if (fee.parsedStatus != FeeStatus.PAID) {
                                        Spacer(Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = { onMarkPaid(fee) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, null, Modifier.size(16.dp), tint = StatusPresent)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Mark as Paid & Generate Receipt")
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

    if (showAddSheet) {
        FeeFormSheet(
            onDismiss = { showAddSheet = false },
            onSave = { onSaveFee(it); showAddSheet = false }
        )
    }

    deletingFee?.let { f ->
        ConfirmDeleteDialog(
            title = "Delete fee record?",
            message = "Remove \"${f.title}\"?",
            onConfirm = { onDeleteFee(f.id); deletingFee = null },
            onDismiss = { deletingFee = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeeFormSheet(
    onDismiss: () -> Unit,
    onSave: (FeeRecord) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var term by remember { mutableStateOf("Session 2026–27") }
    var amountText by remember { mutableStateOf("") }
    var dueDateKey by remember { mutableStateOf(SchoolDateUtils.offsetDaysKey(10)) }
    var status by remember { mutableStateOf(FeeStatus.PENDING) }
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
            Text("Add Fee Installment", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Fee Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = term, onValueChange = { term = it }, label = { Text("Term / Period *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter(Char::isDigit).take(7) },
                label = { Text("Amount (₹) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(label = "Due Date", dateKey = dueDateKey, onDateSelected = { dueDateKey = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeeStatus.entries.forEach { st ->
                    FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label) })
                }
            }
            if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (title.isBlank() || term.isBlank() || amt <= 0L) {
                        error = "Enter title, term, and a valid amount."
                    } else {
                        onSave(
                            FeeRecord(
                                title = title.trim(),
                                term = term.trim(),
                                amountInr = amt,
                                dueDateKey = dueDateKey,
                                status = status.name,
                                receiptNo = if (status == FeeStatus.PAID) "JG-REC-${(1000..9999).random()}" else "",
                                paidDateKey = if (status == FeeStatus.PAID) SchoolDateUtils.todayKey() else null
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Fee Entry") }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
