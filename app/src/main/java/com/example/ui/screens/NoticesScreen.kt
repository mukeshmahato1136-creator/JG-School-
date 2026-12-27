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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.NoticeCategory
import com.example.data.NoticeItem
import com.example.data.SchoolDateUtils
import com.example.ui.UiState
import com.example.ui.components.ConfirmDeleteDialog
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

@Composable
fun NoticesScreen(
    noticesState: UiState<List<NoticeItem>>,
    onSaveNotice: (NoticeItem) -> Unit,
    onTogglePin: (NoticeItem) -> Unit,
    onMarkRead: (NoticeItem) -> Unit,
    onDeleteNotice: (String) -> Unit
) {
    var categoryFilter by remember { mutableStateOf<NoticeCategory?>(null) }
    var readingNotice by remember { mutableStateOf<NoticeItem?>(null) }
    var editingNotice by remember { mutableStateOf<NoticeItem?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var deletingNotice by remember { mutableStateOf<NoticeItem?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNotice = null
                    showFormSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("notices_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Publish Notice")
            }
        }
    ) { innerPadding ->
        when (noticesState) {
            is UiState.Loading -> LoadingBox(Modifier.padding(innerPadding))
            is UiState.Error -> Box(Modifier.padding(innerPadding).padding(16.dp)) {
                ErrorStateCard(noticesState.message)
            }
            is UiState.Success -> {
                val all = noticesState.data
                val filtered = if (categoryFilter == null) all else all.filter { it.parsedCategory == categoryFilter }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = categoryFilter == null,
                                    onClick = { categoryFilter = null },
                                    label = { Text("All (${all.size})") }
                                )
                            }
                            items(NoticeCategory.entries) { cat ->
                                val count = all.count { it.parsedCategory == cat }
                                FilterChip(
                                    selected = categoryFilter == cat,
                                    onClick = { categoryFilter = if (categoryFilter == cat) null else cat },
                                    label = { Text("${cat.label} ($count)") }
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = if (all.isEmpty()) "No school notices yet" else "No notices in this category",
                                subtitle = "Publish circulars, exam alerts, event schedules, and holiday notices.",
                                primaryActionLabel = "Publish Notice",
                                onPrimaryAction = {
                                    editingNotice = null
                                    showFormSheet = true
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { notice ->
                            NoticeCard(
                                notice = notice,
                                onOpen = {
                                    readingNotice = notice
                                    onMarkRead(notice)
                                },
                                onTogglePin = { onTogglePin(notice) }
                            )
                        }
                    }
                }
            }
        }
    }

    readingNotice?.let { notice ->
        NoticeReaderSheet(
            notice = notice,
            onDismiss = { readingNotice = null },
            onTogglePin = {
                onTogglePin(notice)
                readingNotice = notice.copy(pinned = !notice.pinned)
            },
            onEdit = {
                readingNotice = null
                editingNotice = notice
                showFormSheet = true
            },
            onDelete = {
                readingNotice = null
                deletingNotice = notice
            }
        )
    }

    if (showFormSheet) {
        NoticeFormSheet(
            initial = editingNotice,
            onDismiss = { showFormSheet = false },
            onSave = { notice ->
                onSaveNotice(notice)
                showFormSheet = false
            }
        )
    }

    deletingNotice?.let { notice ->
        ConfirmDeleteDialog(
            title = "Delete notice?",
            message = "Remove \"${notice.title}\" from the notice board?",
            onConfirm = {
                onDeleteNotice(notice.id)
                deletingNotice = null
            },
            onDismiss = { deletingNotice = null }
        )
    }
}

private fun noticeColors(cat: NoticeCategory): Pair<Color, Color> = when (cat) {
    NoticeCategory.EXAM -> StatusAbsentBg to StatusAbsent
    NoticeCategory.EVENT -> StatusExcusedBg to StatusExcused
    NoticeCategory.HOLIDAY -> StatusPresentBg to StatusPresent
    NoticeCategory.ACADEMIC -> Color(0xFFEDE9FE) to Color(0xFF6D28D9)
    NoticeCategory.GENERAL -> StatusLateBg to StatusLate
}

@Composable
private fun NoticeCard(
    notice: NoticeItem,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit
) {
    val (catBg, catFg) = noticeColors(notice.parsedCategory)
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (notice.pinned) 1.5.dp else 1.dp,
            color = if (notice.pinned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!notice.read) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                        )
                    }
                    StatusPill(
                        label = notice.parsedCategory.label,
                        containerColor = catBg,
                        contentColor = catFg
                    )
                    if (notice.pinned) {
                        StatusPill(
                            label = "Pinned",
                            containerColor = StatusLateBg,
                            contentColor = StatusLate
                        )
                    }
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = stringResource(R.string.cd_pin),
                        tint = if (notice.pinned) StatusLate else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = if (!notice.read) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = notice.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${notice.author} • ${SchoolDateUtils.formatDisplay(notice.dateKey)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoticeReaderSheet(
    notice: NoticeItem,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val (catBg, catFg) = noticeColors(notice.parsedCategory)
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(notice.parsedCategory.label, catBg, catFg)
                if (notice.pinned) StatusPill("Pinned", StatusLateBg, StatusLate)
            }
            Text(
                text = notice.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "By ${notice.author} • ${SchoolDateUtils.formatDisplay(notice.dateKey)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = notice.body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePin,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PushPin, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (notice.pinned) "Unpin" else "Pin")
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Edit, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoticeFormSheet(
    initial: NoticeItem?,
    onDismiss: () -> Unit,
    onSave: (NoticeItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var author by remember { mutableStateOf(initial?.author ?: "Principal Office") }
    var category by remember { mutableStateOf(initial?.parsedCategory ?: NoticeCategory.GENERAL) }
    var pinned by remember { mutableStateOf(initial?.pinned ?: false) }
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
                text = if (initial == null) "Publish Notice" else "Edit Notice",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Notice Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(NoticeCategory.entries) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }
            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                label = { Text("Issued By / Department") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Circular Message *") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pin to top of notice board", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = pinned, onCheckedChange = { pinned = it })
            }
            if (error != null) {
                Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    if (title.isBlank() || body.isBlank()) {
                        error = "Title and circular message are required."
                    } else {
                        onSave(
                            NoticeItem(
                                id = initial?.id ?: "",
                                title = title.trim(),
                                body = body.trim(),
                                category = category.name,
                                author = author.trim().ifBlank { "Principal Office" },
                                dateKey = initial?.dateKey ?: SchoolDateUtils.todayKey(),
                                pinned = pinned,
                                read = initial?.read ?: false
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (initial == null) "Publish Notice" else "Update Notice")
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
