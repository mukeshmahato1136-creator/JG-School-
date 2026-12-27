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
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamResult
import com.example.data.SchoolConstants
import com.example.ui.UiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorStateCard
import com.example.ui.components.LoadingBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.subjectColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsScreen(
    examsState: UiState<List<ExamResult>>,
    onSaveExam: (ExamResult) -> Unit,
    onDeleteExam: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTerm by remember { mutableStateOf("Mid Term") }
    var editingExam by remember { mutableStateOf<ExamResult?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var deletingExam by remember { mutableStateOf<ExamResult?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Exams & Report Card", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingExam = null; showSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Result")
            }
        }
    ) { innerPadding ->
        when (examsState) {
            is UiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is UiState.Error -> Box(Modifier.padding(innerPadding).padding(16.dp)) { ErrorStateCard(examsState.message) }
            is UiState.Success -> {
                val all = examsState.data
                val terms = remember(all) {
                    (SchoolConstants.EXAM_TERMS + all.map { it.term }).distinct()
                }
                val termResults = all.filter { it.term == selectedTerm }
                val totalObtained = termResults.sumOf { it.marksObtained }
                val totalMax = termResults.sumOf { it.maxMarks }
                val overallPct = if (totalMax > 0L) ((totalObtained * 100L) / totalMax).toInt() else 0
                val overallGrade = SchoolConstants.computeGrade(totalObtained, totalMax)

                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(terms) { term ->
                                FilterChip(
                                    selected = selectedTerm == term,
                                    onClick = { selectedTerm = term },
                                    label = { Text(term) }
                                )
                            }
                        }
                    }

                    if (termResults.isNotEmpty()) {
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(selectedTerm, style = MaterialTheme.typography.labelLarge, color = Color(0xFFFDE68A))
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "$overallPct%",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "$totalObtained / $totalMax Marks",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color(0xFFF59E0B)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Grade", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1E293B))
                                            Text(overallGrade, style = MaterialTheme.typography.headlineLarge, color = Color(0xFF1E293B), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (termResults.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Grade,
                                title = "No marks for $selectedTerm",
                                subtitle = "Tap + to enter subject marks and calculate grades automatically.",
                                primaryActionLabel = "Add Marks",
                                onPrimaryAction = { editingExam = null; showSheet = true }
                            )
                        }
                    } else {
                        items(termResults, key = { it.id }) { exam ->
                            val sColor = subjectColor(exam.subject)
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exam.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            if (exam.remark.isNotBlank()) {
                                                Text(exam.remark, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        StatusPill(
                                            label = "Grade ${exam.grade}",
                                            containerColor = sColor.copy(alpha = 0.14f),
                                            contentColor = sColor
                                        )
                                        IconButton(onClick = { editingExam = exam; showSheet = true }) {
                                            Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { deletingExam = exam }) {
                                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { (exam.percentage / 100f).coerceIn(0f, 1f) },
                                        color = sColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp))
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${exam.marksObtained} / ${exam.maxMarks}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${exam.percentage}%", style = MaterialTheme.typography.labelMedium, color = sColor, fontWeight = FontWeight.Bold)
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
        ExamFormSheet(
            initial = editingExam,
            defaultTerm = selectedTerm,
            onDismiss = { showSheet = false },
            onSave = { onSaveExam(it); showSheet = false }
        )
    }

    deletingExam?.let { ex ->
        ConfirmDeleteDialog(
            title = "Delete result?",
            message = "Remove ${ex.subject} marks for ${ex.term}?",
            onConfirm = { onDeleteExam(ex.id); deletingExam = null },
            onDismiss = { deletingExam = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamFormSheet(
    initial: ExamResult?,
    defaultTerm: String,
    onDismiss: () -> Unit,
    onSave: (ExamResult) -> Unit
) {
    var term by remember { mutableStateOf(initial?.term ?: defaultTerm) }
    var subject by remember { mutableStateOf(initial?.subject ?: SchoolConstants.SUBJECTS.first()) }
    var obtainedText by remember { mutableStateOf(initial?.marksObtained?.toString() ?: "") }
    var maxText by remember { mutableStateOf((initial?.maxMarks ?: 100L).toString()) }
    var remark by remember { mutableStateOf(initial?.remark ?: "") }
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
            Text(if (initial == null) "Add Exam Marks" else "Edit Exam Marks", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolConstants.EXAM_TERMS) { t ->
                    FilterChip(selected = term == t, onClick = { term = t }, label = { Text(t) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolConstants.SUBJECTS) { s ->
                    FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = obtainedText,
                    onValueChange = { obtainedText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Marks Obtained *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = maxText,
                    onValueChange = { maxText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Max Marks *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(value = remark, onValueChange = { remark = it }, label = { Text("Teacher Remark") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(
                onClick = {
                    val obt = obtainedText.toLongOrNull()
                    val max = maxText.toLongOrNull()
                    if (obt == null || max == null || max <= 0L || obt > max) {
                        error = "Enter valid marks (obtained must not exceed max marks)."
                    } else {
                        onSave(
                            ExamResult(
                                id = initial?.id ?: "",
                                term = term,
                                subject = subject,
                                marksObtained = obt,
                                maxMarks = max,
                                grade = SchoolConstants.computeGrade(obt, max),
                                remark = remark.trim()
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save Result") }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
