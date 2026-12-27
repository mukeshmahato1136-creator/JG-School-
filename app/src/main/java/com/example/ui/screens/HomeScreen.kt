package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AttendanceRecord
import com.example.data.AttendanceStatus
import com.example.data.FeeRecord
import com.example.data.FeeStatus
import com.example.data.HomeworkItem
import com.example.data.NoticeItem
import com.example.data.SchoolDateUtils
import com.example.data.UserProfile
import com.example.data.formatInr
import com.example.ui.UiState
import com.example.ui.components.SchoolAsyncImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusLate
import com.example.ui.theme.StatusLateBg
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.subjectColor
import java.util.Calendar

@Composable
fun HomeScreen(
    displayName: String,
    profileState: UiState<UserProfile?>,
    attendanceState: UiState<List<AttendanceRecord>>,
    homeworkState: UiState<List<HomeworkItem>>,
    noticesState: UiState<List<NoticeItem>>,
    feesState: UiState<List<FeeRecord>>,
    onNavigateAttendance: () -> Unit,
    onNavigateHomework: () -> Unit,
    onNavigateNotices: () -> Unit,
    onOpenTimetable: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenLeaves: () -> Unit,
    onOpenDirectory: () -> Unit,
    onLoadSampleData: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val homework = (homeworkState as? UiState.Success)?.data.orEmpty()
    val notices = (noticesState as? UiState.Success)?.data.orEmpty()
    val fees = (feesState as? UiState.Success)?.data.orEmpty()

    val studentName = profile?.displayName?.ifBlank { displayName } ?: displayName
    val classLabel = listOfNotNull(
        profile?.studentClass?.takeIf { it.isNotBlank() },
        profile?.section?.takeIf { it.isNotBlank() }
    ).joinToString(" - ").ifBlank { "Class 10 - A" }

    val attendancePct = if (attendance.isEmpty()) 0 else {
        val presentish = attendance.count {
            it.parsedStatus == AttendanceStatus.PRESENT ||
                it.parsedStatus == AttendanceStatus.LATE ||
                it.parsedStatus == AttendanceStatus.EXCUSED
        }
        (presentish * 100) / attendance.size
    }
    val pendingHomework = homework.count { !it.completed }
    val unreadNotices = notices.count { !it.read }
    val pendingFeeTotal = fees
        .filter { it.parsedStatus != FeeStatus.PAID }
        .sumOf { it.amountInr }

    val isEmptyWorkspace = attendance.isEmpty() && homework.isEmpty() && notices.isEmpty() &&
        attendanceState is UiState.Success && homeworkState is UiState.Success && noticesState is UiState.Success

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 4..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Campus Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                tonalElevation = 2.dp,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                ) {
                    SchoolAsyncImage(
                        resId = R.drawable.img_school_hero,
                        contentDescription = stringResource(R.string.cd_campus_hero),
                        modifier = Modifier.fillMaxSize()
                    )
                    // Deep navy scrim for crisp legibility
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x330E223D),
                                        Color(0xBB0E223D),
                                        Color(0xEE0E223D)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE68A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "JG School",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFF59E0B)
                            ) {
                                Text(
                                    text = classLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF1E293B),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "$greeting,",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = studentName.substringBefore(" "),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = SchoolDateUtils.formatDisplay(SchoolDateUtils.todayKey()),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }
                }
            }
        }

        // First-launch Sample Data Banner
        if (isEmptyWorkspace) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Start with JG School Demo Data",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Populate attendance, homework, notices, timetable, exams, fees & staff in one tap.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onLoadSampleData,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("load_sample_data_button")
                        ) {
                            Text(stringResource(R.string.load_sample_data))
                        }
                    }
                }
            }
        }

        // 2x2 Key Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        icon = Icons.Rounded.CheckCircle,
                        title = "Attendance",
                        value = if (attendance.isEmpty()) "—" else "$attendancePct%",
                        subtitle = if (attendance.isEmpty()) "No logs yet" else "${attendance.size} sessions",
                        accentColor = if (attendancePct >= 75 || attendance.isEmpty()) StatusPresent else StatusAbsent,
                        accentBg = if (attendancePct >= 75 || attendance.isEmpty()) StatusPresentBg else StatusAbsentBg,
                        onClick = onNavigateAttendance,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_attendance")
                    )
                    DashboardStatCard(
                        icon = Icons.Rounded.Assignment,
                        title = "Homework",
                        value = "$pendingHomework",
                        subtitle = if (pendingHomework == 1) "1 pending" else "$pendingHomework pending",
                        accentColor = Color(0xFF2563EB),
                        accentBg = Color(0xFFDBEAFE),
                        onClick = onNavigateHomework,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_homework")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStatCard(
                        icon = Icons.Rounded.Campaign,
                        title = "Notices",
                        value = "$unreadNotices",
                        subtitle = if (unreadNotices == 0) "All caught up" else "Unread alerts",
                        accentColor = StatusLate,
                        accentBg = StatusLateBg,
                        onClick = onNavigateNotices,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_notices")
                    )
                    DashboardStatCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Fee Dues",
                        value = if (fees.isEmpty()) "—" else formatInr(pendingFeeTotal),
                        subtitle = if (pendingFeeTotal == 0L && fees.isNotEmpty()) "All paid" else "Pending balance",
                        accentColor = if (pendingFeeTotal > 0L) StatusAbsent else StatusPresent,
                        accentBg = if (pendingFeeTotal > 0L) StatusAbsentBg else StatusPresentBg,
                        onClick = onOpenFees,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_stat_fees")
                    )
                }
            }
        }

        // Quick Campus Access Hub
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Campus Modules")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickModuleTile(
                        icon = Icons.Rounded.Schedule,
                        label = "Timetable",
                        tint = Color(0xFF2563EB),
                        onClick = onOpenTimetable,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_timetable")
                    )
                    QuickModuleTile(
                        icon = Icons.Rounded.Grade,
                        label = "Exams",
                        tint = Color(0xFF7C3AED),
                        onClick = onOpenExams,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_exams")
                    )
                    QuickModuleTile(
                        icon = Icons.Rounded.EventNote,
                        label = "Leave",
                        tint = Color(0xFF0D9488),
                        onClick = onOpenLeaves,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_leave")
                    )
                    QuickModuleTile(
                        icon = Icons.Rounded.Contacts,
                        label = "Faculty",
                        tint = Color(0xFFD97706),
                        onClick = onOpenDirectory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_faculty")
                    )
                }
            }
        }

        // Recent Notices Preview
        if (notices.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Latest Notices",
                        actionLabel = "See All",
                        onActionClick = onNavigateNotices
                    )
                    notices.take(2).forEach { notice ->
                        Surface(
                            onClick = onNavigateNotices,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (notice.pinned) StatusLateBg else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (notice.pinned) Icons.Rounded.PushPin else Icons.Rounded.Campaign,
                                            contentDescription = null,
                                            tint = if (notice.pinned) StatusLate else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = notice.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${notice.author} • ${SchoolDateUtils.formatShort(notice.dateKey)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Homework Preview
        val upcomingHw = homework.filter { !it.completed }.take(3)
        if (upcomingHw.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Due Soon Homework",
                        actionLabel = "See All",
                        onActionClick = onNavigateHomework
                    )
                    upcomingHw.forEach { hw ->
                        val sColor = subjectColor(hw.subject)
                        Surface(
                            onClick = onNavigateHomework,
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(sColor)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hw.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = hw.subject,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    label = SchoolDateUtils.formatShort(hw.dueDateKey),
                                    containerColor = sColor.copy(alpha = 0.12f),
                                    contentColor = sColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    accentBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = CircleShape,
                    color = accentBg,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickModuleTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
