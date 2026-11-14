package com.monayem.crono

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monayem.crono.data.AppDatabase
import com.monayem.crono.data.ClassTestEntry
import com.monayem.crono.data.ExamEntry
import com.monayem.crono.data.ExamModePreferenceManager
import com.monayem.crono.data.ScheduleEntry
import com.monayem.crono.data.Subject
import com.monayem.crono.data.TimeUtils
import com.monayem.crono.ui.schedule.ScheduleViewModel
import com.monayem.crono.ui.schedule.ScheduleViewModelFactory
import com.monayem.crono.ui.theme.CronoTheme
import com.monayem.crono.ui.theme.LocalFontSizes
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: ScheduleViewModel by viewModels {
        ScheduleViewModelFactory(AppDatabase.getDatabase(this).scheduleDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Crono)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    var selectedSubjectDetails by remember { mutableStateOf<Subject?>(null) }

    var showCTConfirmation by remember { mutableStateOf<Pair<Subject, ClassTestEntry>?>(null) }
    var showAllCTsDialog by remember { mutableStateOf(showAllCTsInitial.value) }

    var isExamMode by remember { mutableStateOf(ExamModePreferenceManager.getExamMode(context)) }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(exams) {
        if (exams.isEmpty() && isExamMode) {
            isExamMode = false
            ExamModePreferenceManager.setExamMode(context, false)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(10000)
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
                ctDate.before(today) || if (ct.date == todayDateStr) isTimePassed(ct.startTime, currentTime)
                else false
            } catch (e: Exception) {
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
            } catch (e: Exception) {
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
    val showExamNotification = !isExamModeActive && (daysUntilExam in 3..7)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titleText, style = MaterialTheme.typography.titleLarge)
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
            )
        },
        bottomBar = {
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
                        Icon(
                            imageVector = slot1Icon,
                            contentDescription = slot1Label,
                            tint = if (isHomeActive) MaterialTheme.colorScheme.primary else Color.Gray
                        )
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
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {
                        context.startActivity(Intent(context, SecondActivity::class.java))
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.Gray
                        )
                    },
                    label = {
                        Text(
                            text = "Settings",
                            color = Color.Gray,
                            fontWeight = FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedTextColor = Color.Gray
                    )
                )

                val isNotesActive = selectedTab == 2
                NavigationBarItem(
                    selected = isNotesActive,
                    onClick = { selectedTab = 2 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Notes",
                            tint = if (isNotesActive) MaterialTheme.colorScheme.primary else Color.Gray
                        )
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
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                val isAboutActive = selectedTab == 3
                NavigationBarItem(
                    selected = isAboutActive,
                    onClick = { selectedTab = 3 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About",
                            tint = if (isAboutActive) MaterialTheme.colorScheme.primary else Color.Gray
                        )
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
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        if (isExamMode && exams.isNotEmpty()) {
                            Text(
                                "Exam Routine",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                exams.forEach { (subject, exam) ->
                                    ExamCard(
                                        subject,
                                        exam,
                                        onDetailsClick = { selectedSubjectDetails = it }
                                    )
                                }
                            }
                        } else {
                            if (showExamNotification) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        ExamCountdownCard(daysLeft = daysUntilExam)
                                    }
                                    if (classTests.isNotEmpty()) {
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            onClick = { showAllCTsDialog = true },
                                            color = Color(0xFF3D5A80),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .padding(horizontal = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "CT",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = fontSizes.bodyLarge.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                if (classTests.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                }
                            }

                            if (classTests.isNotEmpty()) {
                                classTests.take(1).forEach { (subject, ct) ->
                                    CTCard(
                                        subject,
                                        ct,
                                        allScheduleEntries,
                                        showViewAll = true,
                                        onViewAllClick = { showAllCTsDialog = true },
                                        onDetailsClick = { selectedSubjectDetails = it }
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) { SegmentedButton(isShortView, onToggle = { isShortView = it }) }
                            Spacer(Modifier.height(16.dp))

                            val currentDay =
                                SimpleDateFormat("EEEE", Locale.US).format(currentTime.time).uppercase()
                            val displayedSchedule =
                                if (isShortView) scheduleByDay.filter { it.key == currentDay } else scheduleByDay

                            if (displayedSchedule.isEmpty()) {
                                EmptyStateCard(if (isShortView) "No classes today!" else "Schedule is empty.")
                            } else {
                                LazyRow(
                                    horizontalArrangement = if (isShortView) Arrangement.Center else Arrangement.spacedBy(
                                        16.dp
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
                                            onDetailsClick = { selectedSubjectDetails = it }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
                2 -> NotesScreen()
                3 -> AboutScreen()
            }
        }
    }

    if (showAllCTsDialog) AllCTsDialog(
        classTests = classTests,
        allScheduleEntries = allScheduleEntries,
        onDismiss = { showAllCTsDialog = false },
        onDetailsClick = { selectedSubjectDetails = it })
    if (selectedSubjectDetails != null) SubjectDetailsDialog(
        subject = selectedSubjectDetails!!,
        onDismiss = { selectedSubjectDetails = null })
    if (showCTConfirmation != null) CTConfirmationDialog(
        subjectAndCT = showCTConfirmation!!,
        viewModel = viewModel,
        onDismiss = { showCTConfirmation = null })
}

@Composable
fun NotesScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Box(modifier = Modifier.padding(20.dp)) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        Text(
            text = "Notes",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your course notes and academic quick memos will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Box(modifier = Modifier.padding(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Text(
            text = "Crono",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Version 3.0",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "A modern, intuitive academic schedule and routine manager for students.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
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
    onDetailsClick: (Subject) -> Unit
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
                        onDetailsClick = { onDetailsClick(it); onDismiss() })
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
            } catch (e: Exception) {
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
        } catch (e: Exception) {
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
fun ExamCountdownCard(daysLeft: Int) {
    val fontSizes = LocalFontSizes.current
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            ); Spacer(Modifier.width(12.dp))
            Text(
                text = "Exam in $daysLeft days!",
                fontSize = fontSizes.bodyLarge.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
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
    onDetailsClick: (Subject) -> Unit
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
    hasCTToday: Boolean,
    isDailyView: Boolean,
    onDetailsClick: (Subject) -> Unit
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
            .clickable { onDetailsClick(subject) }) {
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
                Text(
                    "Room: ${entry.roomNumber}",
                    color = contentColor.copy(alpha = 0.8f),
                    fontSize = fontSizes.bodyMedium.sp
                )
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

@Composable
fun SubjectDetailsDialog(subject: Subject, onDismiss: () -> Unit) {
    val fontSizes = LocalFontSizes.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(subject.name, fontSize = fontSizes.titleMedium.sp) },
        text = {
            Text(
                "Code: ${subject.code}\nInstructor: ${subject.instructor}",
                fontSize = fontSizes.bodyMedium.sp
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "OK",
                    fontSize = fontSizes.bodyMedium.sp
                )
            }
        })
}

fun isCurrentTimeInRange(startStr: String, endStr: String, currentTime: Calendar): Boolean =
    TimeUtils.isCurrentTimeInRange(startStr, endStr, currentTime)

fun isTimePassed(timeStr: String, currentTime: Calendar): Boolean =
    TimeUtils.isTimePassed(timeStr, currentTime)

fun isDailySize(isDaily: Boolean) = isDaily
