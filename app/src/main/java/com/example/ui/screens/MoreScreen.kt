package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchoolConstants
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.SchoolAsyncImage
import com.example.ui.components.StatusPill

@Composable
fun MoreScreen(
    fallbackName: String,
    fallbackEmail: String,
    profileState: UiState<UserProfile?>,
    onSaveProfile: (UserProfile) -> Unit,
    onOpenTimetable: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenLeaves: () -> Unit,
    onOpenDirectory: () -> Unit,
    onLoadSampleData: () -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.ifBlank { fallbackName } ?: fallbackName
    val email = profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail
    val classText = listOfNotNull(
        profile?.studentClass?.takeIf { it.isNotBlank() },
        profile?.section?.takeIf { it.isNotBlank() }
    ).joinToString(" - ").ifBlank { "Class 10 - A" }
    val rollText = profile?.rollNumber?.ifBlank { "14" } ?: "14"
    val houseText = profile?.house?.ifBlank { "Blue House" } ?: "Blue House"

    var showEditProfile by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SchoolAsyncImage(
                            resId = R.drawable.img_student_avatar,
                            contentDescription = stringResource(R.string.cd_student_avatar),
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    label = classText,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                                StatusPill(
                                    label = "Roll $rollText",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        IconButton(onClick = { showEditProfile = true }) {
                            Icon(Icons.Rounded.Edit, stringResource(R.string.cd_edit), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProfileInfoChip("House", houseText)
                        ProfileInfoChip("Admission No.", profile?.admissionNo?.ifBlank { "JG-2026-104" } ?: "JG-2026-104")
                        ProfileInfoChip("Phone", profile?.phone?.ifBlank { "Not set" } ?: "Not set")
                    }
                }
            }
        }

        // Campus Services Menu Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    CampusMenuRow(
                        icon = Icons.Rounded.Schedule,
                        title = "Class Timetable",
                        subtitle = "Mon–Sat period schedule, teachers & rooms",
                        tint = Color(0xFF2563EB),
                        onClick = onOpenTimetable,
                        tag = "more_timetable"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    CampusMenuRow(
                        icon = Icons.Rounded.Grade,
                        title = "Exams & Report Card",
                        subtitle = "Term-wise marks, percentages & grades",
                        tint = Color(0xFF7C3AED),
                        onClick = onOpenExams,
                        tag = "more_exams"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    CampusMenuRow(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Fees & Receipts",
                        subtitle = "Track tuition dues, paid history & receipts",
                        tint = Color(0xFF059669),
                        onClick = onOpenFees,
                        tag = "more_fees"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    CampusMenuRow(
                        icon = Icons.Rounded.EventNote,
                        title = "Leave Applications",
                        subtitle = "Apply for sick, casual or family leave",
                        tint = Color(0xFF0D9488),
                        onClick = onOpenLeaves,
                        tag = "more_leaves"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                    CampusMenuRow(
                        icon = Icons.Rounded.Contacts,
                        title = "Faculty Directory",
                        subtitle = "Principal, class teachers & school helpdesk",
                        tint = Color(0xFFD97706),
                        onClick = onOpenDirectory,
                        tag = "more_directory"
                    )
                }
            }
        }

        // Utility Actions
        item {
            OutlinedButton(
                onClick = onLoadSampleData,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("more_load_sample_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.load_sample_data))
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showEditProfile) {
        EditProfileSheet(
            initial = profile ?: UserProfile(displayName = fallbackName, email = fallbackEmail),
            onDismiss = { showEditProfile = false },
            onSave = {
                onSaveProfile(it)
                showEditProfile = false
            }
        )
    }
}

@Composable
private fun ProfileInfoChip(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

@Composable
private fun CampusMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    initial: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial.displayName) }
    var sClass by remember { mutableStateOf(initial.studentClass) }
    var section by remember { mutableStateOf(initial.section) }
    var roll by remember { mutableStateOf(initial.rollNumber) }
    var house by remember { mutableStateOf(initial.house.ifBlank { SchoolConstants.HOUSES.first() }) }
    var admissionNo by remember { mutableStateOf(initial.admissionNo) }
    var phone by remember { mutableStateOf(initial.phone) }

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
            Text("Edit Student Profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = sClass, onValueChange = { sClass = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1.3f))
                OutlinedTextField(value = section, onValueChange = { section = it }, label = { Text("Section") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Text("House", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolConstants.HOUSES) { h ->
                    FilterChip(selected = house == h, onClick = { house = h }, label = { Text(h) })
                }
            }
            OutlinedTextField(value = admissionNo, onValueChange = { admissionNo = it }, label = { Text("Admission No.") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            displayName = name.trim().ifBlank { "Student" },
                            studentClass = sClass.trim(),
                            section = section.trim(),
                            rollNumber = roll.trim(),
                            house = house,
                            admissionNo = admissionNo.trim(),
                            phone = phone.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) { Text("Save Profile") }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
