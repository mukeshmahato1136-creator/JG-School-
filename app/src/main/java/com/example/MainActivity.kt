package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.signOutUser
import com.example.data.SchoolRepository
import com.example.ui.SchoolViewModel
import com.example.ui.UiState
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.LeaveScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.theme.JGSchoolTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JGSchoolTheme {
                AppContent()
            }
        }
    }
}

enum class MainTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    ATTENDANCE(R.string.nav_attendance, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, "nav_attendance"),
    HOMEWORK(R.string.nav_homework, Icons.Rounded.Assignment, Icons.Outlined.Assignment, "nav_homework"),
    NOTICES(R.string.nav_notices, Icons.Rounded.Campaign, Icons.Outlined.Campaign, "nav_notices"),
    MORE(R.string.nav_campus, Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_more")
}

enum class CampusSubScreen {
    TIMETABLE,
    EXAMS,
    FEES,
    LEAVES,
    DIRECTORY
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email?.substringBefore("@") ?: "Student"
        val email = user.email.orEmpty()
        key(uid) {
            JGSchoolMainApp(
                currentUserId = uid,
                userDisplayName = displayName,
                userEmail = email
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JGSchoolMainApp(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val schoolViewModel: SchoolViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SchoolViewModel(
                    repository = SchoolRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(schoolViewModel) {
        schoolViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val profileState by schoolViewModel.profileState.collectAsStateWithLifecycle()
    val attendanceState by schoolViewModel.attendanceState.collectAsStateWithLifecycle()
    val studentsState by schoolViewModel.studentsState.collectAsStateWithLifecycle()
    val homeworkState by schoolViewModel.homeworkState.collectAsStateWithLifecycle()
    val noticesState by schoolViewModel.noticesState.collectAsStateWithLifecycle()
    val timetableState by schoolViewModel.timetableState.collectAsStateWithLifecycle()
    val examsState by schoolViewModel.examsState.collectAsStateWithLifecycle()
    val feesState by schoolViewModel.feesState.collectAsStateWithLifecycle()
    val leavesState by schoolViewModel.leavesState.collectAsStateWithLifecycle()
    val teachersState by schoolViewModel.teachersState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeSubScreen by rememberSaveable { mutableStateOf<CampusSubScreen?>(null) }

    val profile = (profileState as? UiState.Success)?.data
    val studentName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
    val studentRoll = profile?.rollNumber?.ifBlank { "14" } ?: "14"

    if (activeSubScreen != null) {
        when (activeSubScreen) {
            CampusSubScreen.TIMETABLE -> TimetableScreen(
                timetableState = timetableState,
                onSaveSlot = schoolViewModel::saveTimetableSlot,
                onDeleteSlot = schoolViewModel::deleteTimetableSlot,
                onBack = { activeSubScreen = null }
            )
            CampusSubScreen.EXAMS -> ExamsScreen(
                examsState = examsState,
                onSaveExam = schoolViewModel::saveExamResult,
                onDeleteExam = schoolViewModel::deleteExamResult,
                onBack = { activeSubScreen = null }
            )
            CampusSubScreen.FEES -> FeesScreen(
                feesState = feesState,
                onSaveFee = schoolViewModel::saveFeeRecord,
                onMarkPaid = schoolViewModel::markFeePaid,
                onDeleteFee = schoolViewModel::deleteFeeRecord,
                onBack = { activeSubScreen = null }
            )
            CampusSubScreen.LEAVES -> LeaveScreen(
                leavesState = leavesState,
                onSaveLeave = schoolViewModel::saveLeaveRequest,
                onUpdateStatus = schoolViewModel::updateLeaveStatus,
                onDeleteLeave = schoolViewModel::deleteLeaveRequest,
                onBack = { activeSubScreen = null }
            )
            CampusSubScreen.DIRECTORY -> DirectoryScreen(
                teachersState = teachersState,
                onSaveTeacher = schoolViewModel::saveTeacherContact,
                onDeleteTeacher = schoolViewModel::deleteTeacherContact,
                onBack = { activeSubScreen = null }
            )
            null -> Unit
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (currentTab != MainTab.HOME) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(currentTab.titleRes),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes), maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 840.dp)) {
                        Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    displayName = userDisplayName,
                                    profileState = profileState,
                                    attendanceState = attendanceState,
                                    homeworkState = homeworkState,
                                    noticesState = noticesState,
                                    feesState = feesState,
                                    onNavigateAttendance = { currentTab = MainTab.ATTENDANCE },
                                    onNavigateHomework = { currentTab = MainTab.HOMEWORK },
                                    onNavigateNotices = { currentTab = MainTab.NOTICES },
                                    onOpenTimetable = { activeSubScreen = CampusSubScreen.TIMETABLE },
                                    onOpenExams = { activeSubScreen = CampusSubScreen.EXAMS },
                                    onOpenFees = { activeSubScreen = CampusSubScreen.FEES },
                                    onOpenLeaves = { activeSubScreen = CampusSubScreen.LEAVES },
                                    onOpenDirectory = { activeSubScreen = CampusSubScreen.DIRECTORY },
                                    onLoadSampleData = schoolViewModel::loadSampleSchoolData
                                )
                                MainTab.ATTENDANCE -> AttendanceScreen(
                                    defaultStudentName = studentName,
                                    defaultRollNumber = studentRoll,
                                    attendanceState = attendanceState,
                                    studentsState = studentsState,
                                    onSaveAttendance = schoolViewModel::saveAttendance,
                                    onQuickMark = schoolViewModel::markQuickAttendance,
                                    onDeleteAttendance = schoolViewModel::deleteAttendance,
                                    onSaveStudent = schoolViewModel::saveStudent,
                                    onDeleteStudent = schoolViewModel::deleteStudent
                                )
                                MainTab.HOMEWORK -> HomeworkScreen(
                                    homeworkState = homeworkState,
                                    onSaveHomework = schoolViewModel::saveHomework,
                                    onToggleHomework = schoolViewModel::toggleHomework,
                                    onDeleteHomework = schoolViewModel::deleteHomework
                                )
                                MainTab.NOTICES -> NoticesScreen(
                                    noticesState = noticesState,
                                    onSaveNotice = schoolViewModel::saveNotice,
                                    onTogglePin = schoolViewModel::toggleNoticePin,
                                    onMarkRead = schoolViewModel::markNoticeRead,
                                    onDeleteNotice = schoolViewModel::deleteNotice
                                )
                                MainTab.MORE -> MoreScreen(
                                    fallbackName = userDisplayName,
                                    fallbackEmail = userEmail,
                                    profileState = profileState,
                                    onSaveProfile = schoolViewModel::saveProfile,
                                    onOpenTimetable = { activeSubScreen = CampusSubScreen.TIMETABLE },
                                    onOpenExams = { activeSubScreen = CampusSubScreen.EXAMS },
                                    onOpenFees = { activeSubScreen = CampusSubScreen.FEES },
                                    onOpenLeaves = { activeSubScreen = CampusSubScreen.LEAVES },
                                    onOpenDirectory = { activeSubScreen = CampusSubScreen.DIRECTORY },
                                    onLoadSampleData = schoolViewModel::loadSampleSchoolData,
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
