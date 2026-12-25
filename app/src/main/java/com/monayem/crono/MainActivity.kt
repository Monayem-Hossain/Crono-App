package com.monayem.crono

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.monayem.crono.data.AppDatabase
import com.monayem.crono.data.AssignmentEntity
import com.monayem.crono.data.ClassTestEntry
import com.monayem.crono.data.ExamEntry
import com.monayem.crono.data.ExamModePreferenceManager
import com.monayem.crono.data.JsonImportExportManager
import com.monayem.crono.data.NoteEntity
import com.monayem.crono.data.ScheduleEntry
import com.monayem.crono.data.Subject
import com.monayem.crono.data.TimeUtils
import com.monayem.crono.ui.schedule.ScheduleViewModel
import com.monayem.crono.ui.schedule.ScheduleViewModelFactory
import com.monayem.crono.ui.theme.CronoTheme
import com.monayem.crono.ui.theme.LocalFontSizes
import com.monayem.crono.ui.theme.ThemeManager
import com.monayem.crono.ui.theme.ThemeSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: ScheduleViewModel by viewModels {
        ScheduleViewModelFactory(AppDatabase.getDatabase(this).scheduleDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CronoTheme {
                val schedule by viewModel.schedule.collectAsState()
                val scheduleByDay by viewModel.scheduleByDay.collectAsState()
                val exams by viewModel.examsSorted.collectAsState()
                val classTests by viewModel.classTestsSorted.collectAsState()
                val legendSubjects by viewModel.legendSubjects.collectAsState()
                val allScheduleEntries by viewModel.allScheduleEntries.collectAsState()

                val showAllCTsFromIntent = remember {
                    mutableStateOf(intent?.getBooleanExtra("SHOW_ALL_CTS", false) ?: false)
                }

                MainScreen(
                    viewModel,
                    schedule?.scheduleName ?: "Crono",
                    scheduleByDay,
                    exams,
                    classTests,
                    legendSubjects,
                    allScheduleEntries,
                    showAllCTsFromIntent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ScheduleViewModel,
    titleText: String,
    scheduleByDay: Map<String, List<Triple<String, Subject, ScheduleEntry>>>,
    exams: List<Pair<Subject, ExamEntry>>,
    classTests: List<Pair<Subject, ClassTestEntry>>,
    legendSubjects: List<Subject>,
    allScheduleEntries: List<ScheduleEntry>,
    showAllCTsInitial: MutableState<Boolean>
) {
    val context = LocalContext.current
    val fontSizes = LocalFontSizes.current
    var isShortView by remember { mutableStateOf(true) }
    var currentTime by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedSubjectDetails by remember { mutableStateOf<Triple<Subject, String, Boolean>?>(null) }

    var showCTConfirmation by remember { mutableStateOf<Pair<Subject, ClassTestEntry>?>(null) }
    var showAllCTsDialog by remember { mutableStateOf(showAllCTsInitial.value) }

    var isExamMode by remember { mutableStateOf(ExamModePreferenceManager.getExamMode(context)) }
    var selectedTab by remember { mutableIntStateOf(0) }

    var activeEditorNote by remember { mutableStateOf<NoteEntity?>(null) }
    var isNoteEditorOpen by remember { mutableStateOf(false) }

    val notes by viewModel.allNotes.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    var showAddAssignmentDialog by remember { mutableStateOf(false) }

    LaunchedEffect(exams) {
        if (exams.isEmpty() && isExamMode) {
            isExamMode = false
            ExamModePreferenceManager.setExamMode(context, false)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(10000L)
            currentTime = Calendar.getInstance()
        }
    }

    val todayDateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(currentTime.time)

    LaunchedEffect(classTests, currentTime) {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        val pendingCT = classTests.find { (_, ct) ->
            if (ct.isConfirmed) return@find false
            try {
                val ctDate = sdf.parse(ct.date)!!
                val today = sdf.parse(todayDateStr)!!
                ctDate.before(today) || (ct.date == todayDateStr && isTimePassed(
                    ct.startTime,
                    currentTime
                ))
            } catch (_: Exception) {
                false
            }
        }
        if (pendingCT != null) showCTConfirmation = pendingCT
    }

    val examInfo = remember(exams, currentTime) {
        if (exams.isEmpty()) return@remember null
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(
            Calendar.SECOND,
            0
        ); set(Calendar.MILLISECOND, 0)
        }
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        val examDates = exams.mapNotNull { (_, exam) ->
            try {
                Calendar.getInstance().apply {
                    time = sdf.parse(exam.date)!!; set(
                    Calendar.HOUR_OF_DAY,
                    0
                ); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
            } catch (_: Exception) {
                null
            }
        }.sorted()
        if (examDates.isEmpty()) return@remember null
        val firstExam = examDates.first()
        val lastExam = examDates.last()
        val nextExam = examDates.find { it.timeInMillis >= today.timeInMillis }
        val daysLeft =
            nextExam?.let { ((it.timeInMillis - today.timeInMillis) / (1000 * 60 * 60 * 24)).toInt() }
                ?: -1
        val isInExamPeriod = today.timeInMillis in firstExam.timeInMillis..lastExam.timeInMillis
        Triple(daysLeft, isInExamPeriod, nextExam != null)
    }

    val daysUntilExam = examInfo?.first ?: -1
    val isInExamPeriod = examInfo?.second ?: false
    val isExamModeActive = isInExamPeriod || (daysUntilExam in 0..2)

    val displayTitle = when (selectedTab) {
        0 -> if (isExamMode && exams.isNotEmpty()) "Crono" else "Crono"
        1 -> "Tasks & Deadlines"
        2 -> "Notes"
        3 -> "About Crono"
        else -> "Crono"
    }

    Scaffold(
        topBar = {
            if (!isNoteEditorOpen && selectedTab != 3) {
                TopAppBar(
                    windowInsets = TopAppBarDefaults.windowInsets,
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_crono_logo),
                                contentDescription = "Crono Logo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    displayTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (selectedTab == 0 && isExamMode && exams.isNotEmpty()) {
                                    Text(
                                        "EXAM ROUTINE ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!isNoteEditorOpen && selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddAssignmentDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task / Deadline",
                        tint = Color.White
                    )
                }
            }
        },
        bottomBar = {
            if (!isNoteEditorOpen) {
                Column {
                    androidx.compose.material3.HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        val isHomeActive = selectedTab == 0
                        val hasExams = exams.isNotEmpty()

                        val slot1Icon = when {
                            !isHomeActive || !hasExams -> Icons.Default.Home
                            !isExamMode -> Icons.Default.DateRange
                            else -> Icons.AutoMirrored.Filled.List
                        }

                        val slot1Label = when {
                            !isHomeActive || !hasExams -> "Home"
                            !isExamMode -> "Exam"
                            else -> "Class"
                        }

                        NavigationBarItem(
                            selected = isHomeActive,
                            onClick = {
                                if (!isHomeActive) {
                                    selectedTab = 0
                                } else if (hasExams) {
                                    val newMode = !isExamMode
                                    isExamMode = newMode
                                    ExamModePreferenceManager.setExamMode(context, newMode)
                                }
                            },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isHomeActive) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(2.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(1.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                    Icon(
                                        imageVector = slot1Icon,
                                        contentDescription = slot1Label,
                                        tint = if (isHomeActive) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = slot1Label,
                                    color = if (isHomeActive) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (isHomeActive) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )

                        val isTasksActive = selectedTab == 1
                        val pendingTasksCount = assignments.count { !it.isCompleted }
                        NavigationBarItem(
                            selected = isTasksActive,
                            onClick = { selectedTab = 1 },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isTasksActive) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(2.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(1.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                    Box {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Tasks",
                                            tint = if (isTasksActive) MaterialTheme.colorScheme.primary else Color.Gray
                                        )
                                        if (pendingTasksCount > 0) {
                                            Surface(
                                                color = Color(0xFFEF4444),
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .offset(x = 6.dp, y = (-4).dp)
                                            ) {
                                                Text(
                                                    text = if (pendingTasksCount > 99) "99+" else "$pendingTasksCount",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = "Tasks",
                                    color = if (isTasksActive) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (isTasksActive) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )

                        val isNotesActive = selectedTab == 2
                        NavigationBarItem(
                            selected = isNotesActive,
                            onClick = { selectedTab = 2 },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isNotesActive) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(2.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(1.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Notes",
                                        tint = if (isNotesActive) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = "Notes",
                                    color = if (isNotesActive) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (isNotesActive) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )

                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                context.startActivity(Intent(context, SecondActivity::class.java))
                            },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = Color.Gray
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = "Manage",
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )

                        val isAboutActive = selectedTab == 3
                        NavigationBarItem(
                            selected = isAboutActive,
                            onClick = { selectedTab = 3 },
                            icon = {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isAboutActive) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(2.dp)
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(1.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    } else {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "About",
                                        tint = if (isAboutActive) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = "About",
                                    color = if (isAboutActive) MaterialTheme.colorScheme.primary else Color.Gray,
                                    fontWeight = if (isAboutActive) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isNoteEditorOpen) PaddingValues(0.dp) else padding)
        ) {
            if (isNoteEditorOpen) {
                NoteEditorScreen(
                    existingNote = activeEditorNote,
                    subjects = subjects,
                    onAddNote = { viewModel.addNote(it) },
                    onUpdateNote = { viewModel.updateNote(it) },
                    onDeleteNote = { viewModel.deleteNote(it) },
                    onClose = {
                        isNoteEditorOpen = false
                        activeEditorNote = null
                    }
                )
            } else {
                when (selectedTab) {
                    0 -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            // Filter out past CTs & Exams relative to today
                            val upcomingCTs = remember(classTests, todayDateStr) {
                                classTests.filter { (_, ct) ->
                                    getRemainingDaysText(ct.date, todayDateStr) != "Passed"
                                }
                            }
                            val upcomingExams = remember(exams, todayDateStr) {
                                exams.filter { (_, exam) ->
                                    getRemainingDaysText(exam.date, todayDateStr) != "Passed"
                                }
                            }

                            val nextCTPair = upcomingCTs.firstOrNull()
                            val ctSubject = nextCTPair?.first
                            val ctEntry = nextCTPair?.second
                            val hasUpcomingCT = nextCTPair != null

                            val nextExamPair = upcomingExams.firstOrNull()
                            val examSubject = nextExamPair?.first
                            val examEntry = nextExamPair?.second
                            val hasUpcomingExam = nextExamPair != null

                            if (hasUpcomingCT && hasUpcomingExam) {
                                val ctDaysText = getRemainingDaysText(ctEntry!!.date, todayDateStr)
                                val examDaysText = getRemainingDaysText(examEntry!!.date, todayDateStr)

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                    ) {
                                        // Left Part: CT -> Tapping opens upcoming CTs list popup
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    showAllCTsDialog = true
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = Color(0xFF3D5A80),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "CT",
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = fontSizes.labelSmall.sp
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = ctDaysText,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Text(
                                                text = ctSubject!!.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        VerticalDivider(
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .padding(vertical = 8.dp)
                                        )

                                        // Right Part: Exam -> No popup on tap
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = Color(0xFFE53935),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        "Exam",
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = fontSizes.labelSmall.sp
                                                    )
                                                }
                                                if (examSubject!!.note.isNotBlank()) {
                                                    Spacer(Modifier.width(4.dp))
                                                    Surface(
                                                        color = Color(0xFFFFEBEE),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = examSubject.note,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFFE53935),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = examSubject!!.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val examTimeText = if (examEntry!!.startTime.isNotBlank() && examEntry.endTime.isNotBlank()) {
                                                "${examEntry.startTime} - ${examEntry.endTime}"
                                            } else examEntry.startTime
                                            val examSubInfo = if (examTimeText.isNotBlank()) "$examDaysText • $examTimeText" else examDaysText
                                            Text(
                                                text = examSubInfo,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFE53935),
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            } else if (hasUpcomingCT) {
                                val ctDaysText = getRemainingDaysText(ctEntry!!.date, todayDateStr)

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showAllCTsDialog = true
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = Color(0xFF3D5A80),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                "CT",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = fontSizes.labelSmall.sp
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = ctSubject!!.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = ctDaysText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "View CTs",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            } else if (hasUpcomingExam) {
                                val examDaysText = getRemainingDaysText(examEntry!!.date, todayDateStr)

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    border = BorderStroke(1.dp, Color(0xFFE53935).copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        // Left: Exam Tag
                                        Surface(
                                            color = Color(0xFFE53935),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                "Exam",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = fontSizes.labelSmall.sp
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))

                                        // Column: Row 1 Middle & Right, and Row 2 directly beneath course name
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            // Row 1: Course Name (Middle) + Course Note (Right)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = examSubject!!.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (examSubject.note.isNotBlank()) {
                                                    Spacer(Modifier.width(6.dp))
                                                    Surface(
                                                        color = Color(0xFFFFEBEE),
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = examSubject.note,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = Color(0xFFE53935),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            // Row 2 (aligned directly beneath course name): Remaining days • Exam time
                                            val examTimeText = if (examEntry!!.startTime.isNotBlank() && examEntry.endTime.isNotBlank()) {
                                                "${examEntry.startTime} - ${examEntry.endTime}"
                                            } else examEntry.startTime
                                            val examSubInfo = if (examTimeText.isNotBlank()) "$examDaysText • $examTimeText" else examDaysText

                                            Text(
                                                text = examSubInfo,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFE53935),
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }

                            if (isExamMode && upcomingExams.isNotEmpty()) {
                                Text(
                                    "Exam Routine",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    upcomingExams.forEach { (subject, exam) ->
                                        ExamCard(
                                            subject,
                                            exam,
                                            onDetailsClick = { selectedSubjectDetails = Triple(it, exam.date, false) }
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) { SegmentedButton(isShortView, onToggle = { isShortView = it }) }
                                Spacer(Modifier.height(8.dp))

                                val currentDay =
                                    SimpleDateFormat("EEEE", Locale.US).format(currentTime.time).uppercase()
                                val displayedSchedule =
                                    if (isShortView) scheduleByDay.filter { it.key == currentDay } else scheduleByDay

                                if (displayedSchedule.isEmpty()) {
                                    EmptyStateCard(if (isShortView) "No classes today!" else "Schedule is empty.")
                                } else {
                                    LazyRow(
                                        horizontalArrangement = if (isShortView) Arrangement.Center else Arrangement.spacedBy(
                                            8.dp
                                        ),
                                        modifier = if (isShortView) Modifier.fillMaxWidth() else Modifier
                                    ) {
                                        items(displayedSchedule.entries.toList()) { (day, entries) ->
                                            DayColumn(
                                                day = day,
                                                entries = entries,
                                                currentTime = currentTime,
                                                currentDay = currentDay,
                                                classTests = classTests,
                                                isDailyView = isShortView,
                                                onDetailsClick = { sub, date -> selectedSubjectDetails = Triple(sub, date, true) }
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                    1 -> ManageAssignmentsScreen(viewModel = viewModel)
                    2 -> NotesScreen(
                        notes = notes,
                        onOpenEditor = { note ->
                            activeEditorNote = note
                            isNoteEditorOpen = true
                        }
                    )
                    3 -> AboutScreen(viewModel = viewModel)
                }
            }
        }
    }

    if (showAddAssignmentDialog) {
        AddAssignmentDialog(
            subjects = subjects,
            onDismiss = { showAddAssignmentDialog = false },
            onSave = { title, dueDate, priority, courseCode, type, time, note ->
                viewModel.addAssignment(
                    AssignmentEntity(
                        title = title,
                        dueDate = dueDate,
                        priority = priority,
                        courseCode = courseCode,
                        type = type,
                        time = time,
                        note = note
                    )
                )
                showAddAssignmentDialog = false
            }
        )
    }

    if (showAllCTsDialog) AllCTsDialog(
        classTests = classTests,
        allScheduleEntries = allScheduleEntries,
        onDismiss = { showAllCTsDialog = false },
        onDetailsClick = { sub, date -> selectedSubjectDetails = Triple(sub, date, false) })

    if (selectedSubjectDetails != null) {
        val (subjectToView, dateStr, _) = selectedSubjectDetails!!
        val isToday = (dateStr == todayDateStr)
        SubjectDetailsDialog(
            subject = subjectToView,
            viewModel = viewModel,
            isToday = isToday,
            classTestsForSubject = emptyList(),
            allScheduleEntries = allScheduleEntries,
            onDismiss = { selectedSubjectDetails = null }
        )
    }
    if (showCTConfirmation != null) CTConfirmationDialog(
        subjectAndCT = showCTConfirmation!!,
        viewModel = viewModel,
        onDismiss = { showCTConfirmation = null })
}

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onOpenEditor: (NoteEntity?) -> Unit
) {
    val fontSizes = LocalFontSizes.current
    var selectedFilterTab by remember { mutableIntStateOf(0) }

    val filteredNotes = remember(notes, selectedFilterTab) {
        when (selectedFilterTab) {
            1 -> notes.filter { it.subjectId == null }
            2 -> notes.filter { it.subjectId != null }
            else -> notes
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenEditor(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Note")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 2.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedFilterTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedFilterTab == 0,
                    onClick = { selectedFilterTab = 0 },
                    text = { Text("All (${notes.size})") }
                )
                Tab(
                    selected = selectedFilterTab == 1,
                    onClick = { selectedFilterTab = 1 },
                    text = { Text("General (${notes.count { it.subjectId == null }})") }
                )
                Tab(
                    selected = selectedFilterTab == 2,
                    onClick = { selectedFilterTab = 2 },
                    text = { Text("Class (${notes.count { it.subjectId != null }})") }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (filteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when (selectedFilterTab) {
                                1 -> "No general notes yet"
                                2 -> "No class notes yet"
                                else -> "No notes saved yet"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = fontSizes.bodyLarge.sp
                        )
                        Text(
                            text = "Tap + to add a note",
                            color = Color.Gray,
                            fontSize = fontSizes.bodySmall.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onOpenEditor(note) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    note: NoteEntity,
    onClick: () -> Unit
) {
    val fontSizes = LocalFontSizes.current
    val formattedDate = remember(note.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        sdf.format(Date(note.timestamp))
    }

    val badgeColor = note.subjectColor?.let { Color(it) } ?: MaterialTheme.colorScheme.secondaryContainer
    val badgeContentColor = if (badgeColor.luminance() > 0.5f) Color.Black else Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizes.titleMedium.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (!note.subjectCode.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = badgeColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = note.subjectCode,
                            color = badgeContentColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSizes.labelSmall.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "General",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            fontSize = fontSizes.labelSmall.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = note.content,
                    fontSize = fontSizes.bodyMedium.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = formattedDate,
                fontSize = (fontSizes.labelSmall * 0.85f).sp,
                color = Color.Gray
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    existingNote: NoteEntity?,
    subjects: List<Subject>,
    onAddNote: (NoteEntity) -> Unit,
    onUpdateNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit,
    onClose: () -> Unit
) {
    var title by remember { mutableStateOf(existingNote?.title ?: "") }
    var content by remember { mutableStateOf(existingNote?.content ?: "") }
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == existingNote?.subjectId })
    }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val handleSaveAndExit = {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()
        if (trimmedTitle.isNotEmpty() || trimmedContent.isNotEmpty()) {
            val finalTitle = trimmedTitle.ifEmpty { "Untitled Note" }
            val newOrUpdatedNote = existingNote?.copy(
                title = finalTitle,
                content = trimmedContent,
                subjectId = selectedSubject?.id,
                subjectCode = selectedSubject?.code,
                subjectName = selectedSubject?.name,
                subjectColor = selectedSubject?.color,
                timestamp = System.currentTimeMillis()
            ) ?: NoteEntity(
                title = finalTitle,
                content = trimmedContent,
                subjectId = selectedSubject?.id,
                subjectCode = selectedSubject?.code,
                subjectName = selectedSubject?.name,
                subjectColor = selectedSubject?.color,
                timestamp = System.currentTimeMillis()
            )

            if (existingNote == null) {
                onAddNote(newOrUpdatedNote)
            } else {
                onUpdateNote(newOrUpdatedNote)
            }
        }
        onClose()
    }

    BackHandler {
        handleSaveAndExit()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = { },
                navigationIcon = {
                    IconButton(onClick = { handleSaveAndExit() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back and Save"
                        )
                    }
                },
                actions = {
                    if (existingNote != null) {
                        IconButton(onClick = {
                            onDeleteNote(existingNote)
                            onClose()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Note",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    IconButton(onClick = { handleSaveAndExit() }) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save Note",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                Surface(
                    onClick = { dropdownExpanded = true },
                    shape = RoundedCornerShape(50),
                    color = selectedSubject?.color?.let { Color(it).copy(alpha = 0.2f) }
                        ?: MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        selectedSubject?.color?.let { Color(it) }
                            ?: MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = selectedSubject?.color?.let { Color(it) }
                                ?: MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = selectedSubject?.let { "${it.name} (${it.code})" } ?: "General Note",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = selectedSubject?.color?.let { Color(it) }
                                ?: MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("General Note (No Course)") },
                        onClick = {
                            selectedSubject = null
                            dropdownExpanded = false
                        }
                    )
                    subjects.forEach { s ->
                        DropdownMenuItem(
                            text = { Text("${s.name} (${s.code})") },
                            onClick = {
                                selectedSubject = s
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = {
                        Text(
                            "Title",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        )
                    },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    singleLine = false,
                    maxLines = 3,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(4.dp))

                TextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = {
                        Text(
                            "Note",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                )
            }
        }
    }
}

@Composable
fun AboutScreen(viewModel: ScheduleViewModel) {
    val context = LocalContext.current
    val themeManager = remember { ThemeManager.getInstance(context) }
    var themeSettings by remember { mutableStateOf(themeManager.getSettings()) }

    var showDeveloperDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showImportExportDialog by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val modeLabels = mapOf("SYSTEM" to "System Default", "DARK" to "Dark Mode", "WHITE" to "White Mode")
    val styleLabels = mapOf(
        "MATERIAL3" to "Material 3",
        "NEUMORPH" to "Realistic Neumorph",
        "MINIMAL_COUNTDOWN" to "Minimal Countdown",
        "CYBERPUNK" to "Cyberpunk Neon",
        "CLASSIC_PAPER" to "Classic Paper"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Header: Logo, App Name, Version 5.6
        Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 4.dp
        ) {
            Box(modifier = Modifier.padding(18.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.ic_crono_logo),
                    contentDescription = "Crono Logo",
                    modifier = Modifier.size(64.dp)
                )
            }
        }
        Text(
            text = "Crono",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.clickable { showVersionDialog = true }
        ) {
            Text(
                text = "Version 5.6 • Tap for What's New",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

        // 2. Slim Action & Navigation Cards

        // Card 1: Developer Profile Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDeveloperDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Developer Profile",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Developer Profile & Support",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Monayem Hossain • GitHub, Mail, Support & Feedback",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Card 2: Theme Customization Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showThemeDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Theme Settings",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Theme Customization",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Mode: ${modeLabels[themeSettings.mode] ?: "System"} • Style: ${styleLabels[themeSettings.themeStyle] ?: "Material 3"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Card 3: Import / Export Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showImportExportDialog = true },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Import Export",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Import / Export Data",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Backup, restore & section schedule JSON import",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Card 4: Privacy Policy & Legal Info Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showPrivacyDialog = true },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Privacy Policy",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Privacy Policy & Legal Info",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "100% Local encrypted database • License & Notices",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showDeveloperDialog) {
        DeveloperProfileDialog(
            onDismiss = { showDeveloperDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemeCustomizationDialog(
            themeSettings = themeSettings,
            themeManager = themeManager,
            onDismiss = {
                themeSettings = themeManager.getSettings()
                showThemeDialog = false
            }
        )
    }

    if (showImportExportDialog) {
        ImportExportDialog(
            viewModel = viewModel,
            onDismiss = { showImportExportDialog = false }
        )
    }

    if (showVersionDialog) {
        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            title = { Text("What's New in Crono v5.6") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("• App version updated to 5.6 with major redesigns & dual-format JSON support.", fontWeight = FontWeight.Bold)
                    Text("• Redesigned About page with slim navigation cards for Developer Profile, Theme Customization, Import/Export, and Legal Notices.")
                    Text("• Dual-Format JSON Import/Export: Backup full app data, or import section schedule JSONs (auto-mapping section notes and schedule entries).")
                    Text("• Compact two-row Exam card layout with remaining days countdown (3d, 1d, Today) and exam time.")
                    Text("• True last-selected schedule mode persistence across app launches.")
                    Text("• Daily attendance once-per-day persistence with auto-resetting.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) {
                    Text("Awesome")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy & Legal Info") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("100% Local Data Privacy", fontWeight = FontWeight.Bold)
                    Text("All schedules, courses, class tests, exams, tasks, and notes are stored 100% locally on your device in an encrypted Room database. No personal data is collected, tracked, or transmitted to external servers.")
                    HorizontalDivider()
                    Text("Open Source & Licenses", fontWeight = FontWeight.Bold)
                    Text("Built with Kotlin, Jetpack Compose, Material 3, and Android Jetpack Room under open-source software practices.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun DeveloperProfileDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Developer Profile & Support") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Monayem Hossain",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Android Developer, Web Developer & CSE Student",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider()

                Text("Connect & Links:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, "https://github.com/Monayem-Hossain/Crono-App".toUri())
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("GitHub")
                    }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, "https://www.linkedin.com/in/monayem-hossain-235699243".toUri())
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("LinkedIn")
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO, "mailto:monayamhossain2018@gmail.com?subject=Contact%20Crono%20Developer".toUri())
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Email Developer")
                }

                HorizontalDivider()

                Text("Support & Feedback:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_SENDTO,
                            "mailto:monayamhossain2018@gmail.com?subject=Bug%20Report%20/%20Feature%20Request%20-%20Crono%20App".toUri()
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Report Bug / Feature Request")
                }

                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Check out Crono - A modern academic schedule and routine manager for students! GitHub: https://github.com/Monayem-Hossain/Crono-App"
                            )
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Crono App"))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share App")
                }

                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, "https://github.com/Monayem-Hossain/Crono-App".toUri())
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Star / Rate on GitHub")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ThemeCustomizationDialog(
    themeSettings: ThemeSettings,
    themeManager: ThemeManager,
    onDismiss: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(themeSettings.mode) }
    var selectedStyle by remember { mutableStateOf(themeSettings.themeStyle) }

    val modeOptions = listOf(
        "SYSTEM" to "System Default",
        "DARK" to "Dark Mode",
        "WHITE" to "White Mode"
    )

    val styleOptions = listOf(
        "MATERIAL3" to "Material 3",
        "NEUMORPH" to "Realistic Neumorph",
        "MINIMAL_COUNTDOWN" to "Minimal Countdown",
        "CYBERPUNK" to "Cyberpunk Neon",
        "CLASSIC_PAPER" to "Classic Paper"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Theme Customization") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Theme Mode:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                modeOptions.forEach { (modeKey, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedMode = modeKey
                                themeManager.saveMode(modeKey)
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = (selectedMode == modeKey),
                            onClick = {
                                selectedMode = modeKey
                                themeManager.saveMode(modeKey)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                HorizontalDivider()

                Text("Theme Palette Style:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                styleOptions.forEach { (styleKey, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedStyle = styleKey
                                themeManager.saveThemeStyle(styleKey)
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = (selectedStyle == styleKey),
                            onClick = {
                                selectedStyle = styleKey
                                themeManager.saveThemeStyle(styleKey)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
fun ImportExportDialog(
    viewModel: ScheduleViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val fontSizes = LocalFontSizes.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    val subjects by viewModel.subjects.collectAsState()
    val allScheduleEntries by viewModel.allScheduleEntries.collectAsState()
    val exams by viewModel.allExamEntries.collectAsState()
    val classTests by viewModel.allClassTestEntries.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    val notes by viewModel.allNotes.collectAsState()
    val schedule by viewModel.schedule.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var generatedJsonText by remember { mutableStateOf("") }
    var importJsonText by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }
    var showConfirmImportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab, subjects, allScheduleEntries, exams, classTests, assignments, notes) {
        if (selectedTab == 0) {
            generatedJsonText = JsonImportExportManager.createBackupJson(
                subjects = subjects,
                allEntries = allScheduleEntries,
                exams = exams,
                classTests = classTests,
                assignments = assignments,
                notes = notes
            )
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val text = inputStream?.bufferedReader()?.use { reader -> reader.readText() } ?: ""
                importJsonText = text
                Toast.makeText(context, "Loaded JSON file successfully!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading file: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Data Import & Export",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    listOf("Export Data", "Import Data").forEachIndexed { index, label ->
                        val selected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = fontSizes.bodySmall.sp
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    Text(
                        text = "Serialize app data (schedules, courses, CTs, exams, tasks, notes) into a JSON backup:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = generatedJsonText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Exported Backup JSON") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = MaterialTheme.typography.labelSmall
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(generatedJsonText))
                                Toast.makeText(context, "Backup JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy JSON", fontSize = fontSizes.labelSmall.sp)
                        }

                        Button(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, generatedJsonText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export Crono Backup (JSON)"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Share / Save", fontSize = fontSizes.labelSmall.sp)
                        }
                    }
                } else {
                    Text(
                        text = "Paste a JSON string or load a .json file. Supports both Full Backup JSON and Section Schedule JSON:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = { filePickerLauncher.launch("application/json") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Load .json File", fontSize = fontSizes.bodySmall.sp)
                    }

                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        label = { Text("Paste JSON Text Here") },
                        placeholder = { Text("{\"version\": \"5.6\", ...} or {\"section_62_D\": ...}") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = MaterialTheme.typography.labelSmall
                    )

                    Button(
                        onClick = {
                            if (importJsonText.isBlank()) {
                                Toast.makeText(context, "Please paste or load JSON first.", Toast.LENGTH_SHORT).show()
                            } else {
                                val isFullBackup = importJsonText.contains("\"version\"") || importJsonText.contains("\"subjects\"")
                                if (isFullBackup) {
                                    showConfirmImportDialog = true
                                } else {
                                    executeImport(
                                        importJsonText = importJsonText,
                                        viewModel = viewModel,
                                        scheduleId = schedule?.id ?: 1,
                                        context = context,
                                        coroutineScope = coroutineScope,
                                        onSuccess = { onDismiss() }
                                    )
                                }
                            }
                        },
                        enabled = !isProcessing && importJsonText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import & Apply", fontSize = fontSizes.bodySmall.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )

    if (showConfirmImportDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmImportDialog = false },
            title = { Text("Confirm Full Backup Import") },
            text = { Text("Importing a full backup will restore courses, schedule entries, tasks, and notes into your app. Proceed?") },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmImportDialog = false
                        executeImport(
                            importJsonText = importJsonText,
                            viewModel = viewModel,
                            scheduleId = schedule?.id ?: 1,
                            context = context,
                            coroutineScope = coroutineScope,
                            onSuccess = { onDismiss() }
                        )
                    }
                ) {
                    Text("Confirm Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun executeImport(
    importJsonText: String,
    viewModel: ScheduleViewModel,
    scheduleId: Int,
    context: Context,
    coroutineScope: CoroutineScope,
    onSuccess: () -> Unit
) {
    coroutineScope.launch {
        val result = JsonImportExportManager.processImportJson(
            jsonString = importJsonText,
            viewModel = viewModel,
            currentScheduleId = scheduleId
        )
        when (result) {
            is JsonImportExportManager.ImportResult.FullBackupSuccess -> {
                Toast.makeText(context, "Backup Restored! ${result.countSummary}", Toast.LENGTH_LONG).show()
                onSuccess()
            }
            is JsonImportExportManager.ImportResult.SectionScheduleSuccess -> {
                Toast.makeText(
                    context,
                    "Section '${result.sectionName}' Imported! (${result.coursesImported} courses, ${result.entriesImported} routine entries)",
                    Toast.LENGTH_LONG
                ).show()
                onSuccess()
            }
            is JsonImportExportManager.ImportResult.Error -> {
                Toast.makeText(context, "Import Error: ${result.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
fun CTConfirmationDialog(
    subjectAndCT: Pair<Subject, ClassTestEntry>,
    viewModel: ScheduleViewModel,
    onDismiss: () -> Unit
) {
    val (subject, ct) = subjectAndCT
    val fontSizes = LocalFontSizes.current
    var showRescheduleDialog by remember { mutableStateOf(false) }

    if (!showRescheduleDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Class Test Confirmation", fontSize = fontSizes.titleMedium.sp) },
            text = {
                Text(
                    "Was the Class Test for ${subject.name} (on ${ct.date}) taken?",
                    fontSize = fontSizes.bodyMedium.sp
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.deleteClassTestEntry(ct); onDismiss() }) {
                    Text(
                        "Yes, Taken",
                        fontSize = fontSizes.bodyMedium.sp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRescheduleDialog = true
                }) { Text("Reschedule", fontSize = fontSizes.bodyMedium.sp) }
            }
        )
    } else {
        var newDate by remember { mutableStateOf(ct.date) }
        var showTimeInput by remember { mutableStateOf(false) }
        var newTime by remember { mutableStateOf(ct.startTime) }
        var newEndTime by remember { mutableStateOf(ct.endTime) }

        AlertDialog(
            onDismissRequest = { showRescheduleDialog = false },
            title = { Text("Reschedule Class Test", fontSize = fontSizes.titleMedium.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rescheduling for ${subject.name}", fontSize = fontSizes.bodyMedium.sp)
                    OutlinedTextField(
                        value = newDate,
                        onValueChange = { newDate = it },
                        label = { Text("Date (dd-MM-yyyy)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showTimeInput) {
                        OutlinedTextField(
                            value = newTime,
                            onValueChange = { newTime = it },
                            label = { Text("Start Time (HH:mm)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newEndTime,
                            onValueChange = { newEndTime = it },
                            label = { Text("End Time (HH:mm)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newDate.isNotBlank()) {
                        val formattedStart = TimeUtils.parseAndFormatTime(newTime)
                        val formattedEnd =
                            TimeUtils.parseAndFormatTime(newEndTime); viewModel.updateClassTestEntry(
                            ct.copy(
                                date = newDate,
                                startTime = formattedStart,
                                endTime = formattedEnd,
                                isConfirmed = false
                            )
                        ); showRescheduleDialog = false; onDismiss()
                    }
                }) { Text("Confirm", fontSize = fontSizes.bodyMedium.sp) }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        showTimeInput = !showTimeInput
                    }) {
                        Text(
                            if (showTimeInput) "Hide Time" else "Set Time",
                            fontSize = fontSizes.bodyMedium.sp
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showRescheduleDialog = false }) {
                        Text(
                            "Back",
                            fontSize = fontSizes.bodyMedium.sp
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun AllCTsDialog(
    classTests: List<Pair<Subject, ClassTestEntry>>,
    allScheduleEntries: List<ScheduleEntry>,
    onDismiss: () -> Unit,
    onDetailsClick: (Subject, String) -> Unit
) {
    val fontSizes = LocalFontSizes.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("All Class Tests", fontSize = fontSizes.titleMedium.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (classTests.isEmpty()) Text(
                    "No class tests scheduled.",
                    fontSize = fontSizes.bodyMedium.sp
                )
                else classTests.forEach { (subject, ct) ->
                    CTCard(
                        subject,
                        ct,
                        allScheduleEntries,
                        onDetailsClick = { onDetailsClick(it, ct.date); onDismiss() })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "Close",
                    fontSize = fontSizes.bodyMedium.sp
                )
            }
        }
    )
}

@Composable
fun CTCard(
    subject: Subject,
    ct: ClassTestEntry,
    allScheduleEntries: List<ScheduleEntry>,
    showViewAll: Boolean = false,
    onViewAllClick: () -> Unit = {},
    onDetailsClick: (Subject) -> Unit
) {
    val fontSizes = LocalFontSizes.current
    val displayTime = remember(ct, allScheduleEntries) {
        if (ct.startTime.isNotBlank()) {
            if (ct.endTime.isNotBlank()) "${ct.startTime} - ${ct.endTime}" else ct.startTime
        } else {
            try {
                val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
                val ctDate = sdf.parse(ct.date)!!
                val dayOfWeek = SimpleDateFormat("EEEE", Locale.US).format(ctDate).uppercase()
                val entry =
                    allScheduleEntries.find { it.subjectId == subject.id && it.dayOfWeek.uppercase() == dayOfWeek }
                if (entry != null) "${entry.startTime} - ${entry.endTime}" else ""
            } catch (_: Exception) {
                ""
            }
        }
    }

    val remainingDaysText = remember(ct.date) {
        try {
            val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
            val ctDate = sdf.parse(ct.date)!!
            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val ctCal = Calendar.getInstance().apply {
                time = ctDate
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val diffDays =
                ((ctCal.timeInMillis - todayCal.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
            when {
                diffDays < 0 -> "Passed"
                diffDays == 0 -> "Today"
                else -> "${diffDays}d"
            }
        } catch (_: Exception) {
            "CT"
        }
    }

    val cardColor = remember(ct.id, subject.id) {
        val palette = listOf(
            Color(0xFF3D5A80), // Steel Blue
            Color(0xFF2E6B60), // Muted Teal
            Color(0xFF5C527F), // Soft Purple / Dusty Lavender
            Color(0xFF52796F), // Muted Sage
            Color(0xFF457B9D), // Dusty Cyan
            Color(0xFF6B4E71), // Muted Plum
            Color(0xFF3B5998), // Soft Indigo
            Color(0xFF2B4C7E)  // Navy Blue
        )
        val hash = (ct.id * 31 + subject.id).let { if (it < 0) -it else it }
        palette[hash % palette.size]
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick(subject) },
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color.White.copy(alpha = 0.25f), shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = remainingDaysText,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (fontSizes.labelSmall * 0.9f).sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    subject.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizes.titleMedium.sp,
                    color = Color.White
                )
                val infoText =
                    if (displayTime.isNotBlank()) "Date: ${ct.date} | Time: $displayTime" else "Date: ${ct.date}"
                Text(
                    infoText,
                    fontSize = fontSizes.bodySmall.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Normal
                )
            }
            if (showViewAll) {
                Surface(
                    color = Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(6.dp),
                    onClick = onViewAllClick
                ) {
                    Text(
                        "View All",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = fontSizes.bodySmall.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}



@Composable
fun ExamCard(subject: Subject, exam: ExamEntry, onDetailsClick: (Subject) -> Unit) {
    val fontSizes = LocalFontSizes.current
    val backgroundColor = Color(subject.color)
    val contentColor = if (backgroundColor.luminance() > 0.5f) Color.Black else Color.White
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick(subject) },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        exam.date,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        fontSize = fontSizes.bodyLarge.sp
                    ); Text(
                    "EXAM",
                    color = contentColor.copy(alpha = 0.7f),
                    fontSize = fontSizes.labelSmall.sp
                )
                }
                Text(
                    subject.name.uppercase(),
                    fontWeight = FontWeight.Black,
                    color = contentColor,
                    fontSize = fontSizes.titleLarge.sp
                )
                Text(
                    "${exam.startTime} - ${exam.endTime} | Room: ${exam.roomNumber}",
                    color = contentColor.copy(alpha = 0.9f),
                    fontSize = fontSizes.bodyLarge.sp
                )
            }
            if (subject.note.isNotBlank()) {
                Surface(
                    color = contentColor.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(topStart = 8.dp),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = subject.note,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSizes.labelSmall.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String) {
    val fontSizes = LocalFontSizes.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = fontSizes.bodyLarge.sp
            )
        }
    }
}

fun getDateForDayOfWeek(dayName: String, currentTime: Calendar): String {
    val sdfDay = SimpleDateFormat("EEEE", Locale.US)
    val sdfDate = SimpleDateFormat("dd-MM-yyyy", Locale.US)
    val currentWeek = currentTime.get(Calendar.WEEK_OF_YEAR)
    val currentYear = currentTime.get(Calendar.YEAR)

    for (offset in -7..7) {
        val testCal = (currentTime.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offset)
        }
        if (sdfDay.format(testCal.time).equals(dayName, ignoreCase = true)) {
            if (testCal.get(Calendar.WEEK_OF_YEAR) == currentWeek &&
                testCal.get(Calendar.YEAR) == currentYear
            ) {
                return sdfDate.format(testCal.time)
            }
        }
    }
    return ""
}

@Composable
fun DayColumn(
    day: String,
    entries: List<Triple<String, Subject, ScheduleEntry>>,
    currentTime: Calendar,
    currentDay: String,
    classTests: List<Pair<Subject, ClassTestEntry>>,
    isDailyView: Boolean,
    onDetailsClick: (Subject, String) -> Unit
) {
    val fontSizes = LocalFontSizes.current
    val columnDateStr = remember(day, currentTime) {
        getDateForDayOfWeek(day, currentTime)
    }
    Column(modifier = Modifier.width(if (isDailySize(isDailyView)) 320.dp else 260.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                day,
                modifier = Modifier.padding(12.dp),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizes.bodyLarge.sp
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            entries.sortedBy { it.third.startTime }.forEach { (_, subject, entry) ->
                val hasCTOnThisDay = classTests.any { (ctSubject, ct) ->
                    ctSubject.id == subject.id && ct.date == columnDateStr
                }

                ScheduleCard(
                    subject = subject,
                    entry = entry,
                    currentTime = currentTime,
                    currentDay = currentDay,
                    columnDateStr = columnDateStr,
                    hasCTToday = hasCTOnThisDay,
                    isDailyView = isDailyView,
                    onDetailsClick = onDetailsClick
                )
            }
        }
    }
}

@Composable
fun ScheduleCard(
    subject: Subject,
    entry: ScheduleEntry,
    currentTime: Calendar,
    currentDay: String,
    columnDateStr: String,
    hasCTToday: Boolean,
    isDailyView: Boolean,
    onDetailsClick: (Subject, String) -> Unit
) {
    val fontSizes = LocalFontSizes.current
    val isRunning = entry.dayOfWeek.equals(
        currentDay,
        ignoreCase = true
    ) && isCurrentTimeInRange(entry.startTime, entry.endTime, currentTime)

    val color = Color(subject.color)
    val contentColor = if (color.luminance() > 0.5f) Color.Black else Color.White
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick(subject, columnDateStr) }) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "${entry.startTime} - ${entry.endTime}",
                    color = contentColor.copy(alpha = 0.8f),
                    fontSize = fontSizes.bodyLarge.sp
                )
                Text(
                    subject.name,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    fontSize = fontSizes.titleMedium.sp
                )
                if (entry.roomNumber.isNotBlank()) {
                    Text(
                        "Room: ${entry.roomNumber}",
                        color = contentColor.copy(alpha = 0.8f),
                        fontSize = fontSizes.bodyMedium.sp
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End
            ) {
                if (isRunning) {
                    Surface(color = Color.Red, shape = RoundedCornerShape(bottomStart = 8.dp)) {
                        Text(
                            "ON GOING",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSizes.labelSmall.sp
                        )
                    }
                }
                if (hasCTToday) {
                    if (isRunning) Spacer(Modifier.height(2.dp))
                    Surface(
                        color = Color(0xFF3D5A80),
                        shape = RoundedCornerShape(bottomStart = 8.dp)
                    ) {
                        Text(
                            "CT",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSizes.labelSmall.sp
                        )
                    }
                }
            }
            if (subject.note.isNotBlank()) {
                Surface(
                    color = contentColor.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(topStart = 8.dp),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = subject.note,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = contentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontSizes.labelSmall.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedButton(isShortView: Boolean, onToggle: (Boolean) -> Unit) {
    val fontSizes = LocalFontSizes.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        listOf(true to "Today", false to "Full Week").forEach { (value, label) ->
            val selected = isShortView == value
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onToggle(value) }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    label,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSizes.bodyLarge.sp
                )
            }
        }
    }
}

fun getRemainingDaysText(dateStr: String, todayDateStr: String): String {
    if (dateStr.trim() == todayDateStr.trim()) return "Today"
    return try {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        val targetDate = sdf.parse(dateStr.trim())!!
        val todayDate = sdf.parse(todayDateStr.trim())!!
        val diffDays = ((targetDate.time - todayDate.time) / (1000 * 60 * 60 * 24)).toInt()
        if (diffDays == 0) "Today"
        else if (diffDays > 0) "${diffDays}d"
        else "Passed"
    } catch (_: Exception) {
        "Today"
    }
}

@Composable
fun SubjectDetailsDialog(
    subject: Subject,
    viewModel: ScheduleViewModel,
    isToday: Boolean,
    classTestsForSubject: List<Pair<Subject, ClassTestEntry>> = emptyList(),
    allScheduleEntries: List<ScheduleEntry> = emptyList(),
    onDismiss: () -> Unit
) {
    val fontSizes = LocalFontSizes.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(subject.name, fontSize = fontSizes.titleMedium.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Code: ${subject.code}", fontSize = fontSizes.bodyMedium.sp)
                if (subject.instructor.isNotBlank()) {
                    Text("Instructor: ${subject.instructor}", fontSize = fontSizes.bodyMedium.sp)
                }
                if (subject.roomNumber.isNotBlank()) {
                    Text("Room: ${subject.roomNumber}", fontSize = fontSizes.bodyMedium.sp)
                }
                if (subject.note.isNotBlank()) {
                    Text("Note / Tag: ${subject.note}", fontSize = fontSizes.bodyMedium.sp, color = MaterialTheme.colorScheme.primary)
                }

                if (classTestsForSubject.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Upcoming Class Tests:", fontWeight = FontWeight.Bold, fontSize = fontSizes.bodyMedium.sp)
                    classTestsForSubject.forEach { (sub, ct) ->
                        CTCard(
                            subject = sub,
                            ct = ct,
                            allScheduleEntries = allScheduleEntries,
                            onDetailsClick = {}
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun isCurrentTimeInRange(startStr: String, endStr: String, currentTime: Calendar): Boolean =
    TimeUtils.isCurrentTimeInRange(startStr, endStr, currentTime)

fun isTimePassed(timeStr: String, currentTime: Calendar): Boolean =
    TimeUtils.isTimePassed(timeStr, currentTime)

fun isDailySize(isDaily: Boolean) = isDaily
