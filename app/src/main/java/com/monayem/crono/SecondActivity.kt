package com.monayem.crono

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monayem.crono.data.AppDatabase
import com.monayem.crono.data.AssignmentEntity
import com.monayem.crono.data.ClassTestEntry
import com.monayem.crono.data.ExamEntry
import com.monayem.crono.data.ScheduleEntry
import com.monayem.crono.data.Subject
import com.monayem.crono.data.TimeUtils
import com.monayem.crono.ui.schedule.ScheduleViewModel
import com.monayem.crono.ui.schedule.ScheduleViewModelFactory
import com.monayem.crono.ui.theme.ColorUtils
import com.monayem.crono.ui.theme.CronoTheme
import com.monayem.crono.ui.theme.FontSettingsManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SecondActivity : ComponentActivity() {
    private val viewModel: ScheduleViewModel by viewModels {
        ScheduleViewModelFactory(AppDatabase.getDatabase(this).scheduleDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CronoTheme {
                UpdateScheduleScreen(viewModel = viewModel, onNavigateBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateScheduleScreen(viewModel: ScheduleViewModel, onNavigateBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = TopAppBarDefaults.windowInsets,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_crono_logo),
                            contentDescription = "Crono Logo",
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Crono Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Back"
                        )
                    }
                },
                actions = {
                    var showSettings by remember { mutableStateOf(false) }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            Icons.Default.Settings,
                            "Settings"
                        )
                    }
                    if (showSettings) FontSettingsDialog(onDismiss = { showSettings = false })
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Courses") })
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Classes") })
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Exams") })
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("CT") })
                Tab(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    text = { Text("Tasks") })
            }
            when (selectedTab) {
                0 -> ManageCoursesScreen(viewModel)
                1 -> BuildScheduleScreen(viewModel)
                2 -> ManageExamsScreen(viewModel)
                3 -> ManageClassTestsScreen(viewModel)
                4 -> ManageAssignmentsScreen(viewModel)
            }
        }
    }
}

@Composable
fun FontSettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val manager = remember { FontSettingsManager.getInstance(context) }
    var settings by remember { mutableStateOf(manager.getAllSettings()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adjust Font Sizes") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                FontSizeSlider("Schedule Name (Heading)", settings.titleLarge) {
                    settings = settings.copy(titleLarge = it); manager.saveFontSize(
                    "titleLarge",
                    it
                )
                }
                FontSizeSlider("Section Titles (e.g. Exams)", settings.headlineSmall) {
                    settings =
                        settings.copy(headlineSmall = it); manager.saveFontSize("headlineSmall", it)
                }
                FontSizeSlider("Course Name (Cards)", settings.titleMedium) {
                    settings = settings.copy(titleMedium = it); manager.saveFontSize(
                    "titleMedium",
                    it
                )
                }
                FontSizeSlider("Primary Info (Time/Date)", settings.bodyLarge) {
                    settings = settings.copy(bodyLarge = it); manager.saveFontSize("bodyLarge", it)
                }
                FontSizeSlider("Secondary Info (Room)", settings.bodyMedium) {
                    settings = settings.copy(bodyMedium = it); manager.saveFontSize(
                    "bodyMedium",
                    it
                )
                }
                FontSizeSlider(
                    "Small Labels (View All/CT Card Info)",
                    settings.bodySmall
                ) {
                    settings = settings.copy(bodySmall = it); manager.saveFontSize(
                    "bodySmall",
                    it
                )
                }
                FontSizeSlider("Tags (LIVE/CT/EXAM)", settings.labelSmall) {
                    settings = settings.copy(labelSmall = it); manager.saveFontSize(
                    "labelSmall",
                    it
                )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun FontSizeSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text("$label: ${value.toInt()} sp", style = MaterialTheme.typography.bodySmall)
        Slider(value = value, onValueChange = onValueChange, valueRange = 8f..40f)
    }
}

@Composable
fun ManageCoursesScreen(viewModel: ScheduleViewModel) {
    val subjects by viewModel.subjects.collectAsState()
    val schedule by viewModel.schedule.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<Subject?>(null) }

    LaunchedEffect(Unit) {
        if (schedule == null) viewModel.addSchedule("My Schedule")
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, "Add Course")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Your Courses",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(subjects) { subject ->
                CourseCard(
                    subject = subject,
                    onDelete = { viewModel.deleteSubject(it) },
                    onEdit = { subjectToEdit = it }
                )
            }
        }
    }

    if (showAddDialog) {
        AddCourseDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, code, color, instructor, roomNumber, note ->
                schedule?.id?.let { id ->
                    viewModel.addSubject(id, name, code, color, instructor, roomNumber, note)
                }
                showAddDialog = false
            }
        )
    }

    if (subjectToEdit != null) {
        AddCourseDialog(
            subject = subjectToEdit,
            onDismiss = { subjectToEdit = null },
            onSave = { name, code, color, instructor, roomNumber, note ->
                viewModel.updateSubject(
                    subjectToEdit!!.copy(
                        name = name,
                        code = code,
                        color = color,
                        instructor = instructor,
                        roomNumber = roomNumber,
                        note = note
                    )
                )
                subjectToEdit = null
            }
        )
    }
}

@Composable
fun CourseCard(
    subject: Subject,
    onDelete: (Subject) -> Unit,
    onEdit: (Subject) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit(subject) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(subject.color))
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        subject.code,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (subject.instructor.isNotBlank()) {
                        Text(
                            "Instructor: ${subject.instructor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (subject.roomNumber.isNotBlank()) {
                        Text(
                            "Room: ${subject.roomNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { onEdit(subject) }) {
                    Icon(
                        Icons.Default.Edit,
                        "Edit Course",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onDelete(subject) }) {
                    Icon(
                        Icons.Default.Delete,
                        "Delete Course",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val total = subject.presentCount + subject.absentCount
            val percentage = if (total == 0) 100f else (subject.presentCount.toFloat() / total.toFloat()) * 100f
            val attendanceColor = if (percentage >= 75f) Color(0xFF16A34A) else Color(0xFFDC2626)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Attendance Summary: ${subject.presentCount} Present, ${subject.absentCount} Absent (${String.format(Locale.US, "%.1f", percentage)}%)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = attendanceColor
                )
            }

            if (subject.note.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = subject.note,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun BuildScheduleScreen(viewModel: ScheduleViewModel) {
    val days = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    var selectedDay by remember { mutableStateOf(days.first()) }
    val subjects by viewModel.subjects.collectAsState()
    val entriesByDay by viewModel.scheduleByDay.collectAsState()
    var showAddEntry by remember { mutableStateOf(false) }
    var entryToEdit by remember { mutableStateOf<ScheduleEntry?>(null) }

    val entries =
        remember(selectedDay, entriesByDay) { entriesByDay[selectedDay.uppercase()] ?: emptyList() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddEntry = true }) {
                Icon(
                    Icons.Default.Add,
                    "Add Class"
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier
            .padding(padding)
            .padding(16.dp)) {
            ScrollableTabRow(selectedTabIndex = days.indexOf(selectedDay), edgePadding = 0.dp) {
                days.forEach { day ->
                    Tab(
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        text = { Text(day.take(3)) })
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries) { (_, subject, entry) ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .clickable { entryToEdit = entry }) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(4.dp, 40.dp)
                                    .background(Color(subject.color), RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${entry.startTime} - ${entry.endTime}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(subject.name)
                            }
                            IconButton(onClick = { entryToEdit = entry }) {
                                Icon(
                                    Icons.Default.Edit,
                                    null,
                                    tint = Color.Gray
                                )
                            }
                            IconButton(onClick = { viewModel.deleteScheduleEntry(entry) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    null,
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEntry) {
        AddEntryDialog(
            subjects = subjects,
            day = selectedDay,
            onDismiss = { showAddEntry = false },
            onSave = { entry ->
                viewModel.addScheduleEntry(entry)
                showAddEntry = false
            })
    }

    if (entryToEdit != null) {
        AddEntryDialog(
            entry = entryToEdit,
            subjects = subjects,
            day = selectedDay,
            onDismiss = { entryToEdit = null },
            onSave = { entry ->
                viewModel.updateScheduleEntry(entry)
                entryToEdit = null
            })
    }
}

@Composable
fun ManageExamsScreen(viewModel: ScheduleViewModel) {
    val exams by viewModel.examsSorted.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    var showAddExam by remember { mutableStateOf(false) }
    var examToEdit by remember { mutableStateOf<ExamEntry?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                showAddExam = true
            }) { Icon(Icons.Default.Add, "Add Exam") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Exam Routine",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(exams) { (subject, exam) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { examToEdit = exam },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(subject.name, fontWeight = FontWeight.Bold)
                            Text("Date: ${exam.date}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Time: ${exam.startTime} - ${exam.endTime}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "Room: ${exam.roomNumber}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (subject.note.isNotBlank()) {
                                Text(
                                    "Note: ${subject.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { examToEdit = exam }) {
                            Icon(
                                Icons.Default.Edit,
                                null,
                                tint = Color.Gray
                            )
                        }
                        IconButton(onClick = { viewModel.deleteExamEntry(exam) }) {
                            Icon(
                                Icons.Default.Delete,
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddExam) {
        AddExamDialog(subjects = subjects, onDismiss = { showAddExam = false }, onSave = { exam ->
            viewModel.addExamEntry(exam)
            showAddExam = false
        })
    }

    if (examToEdit != null) {
        AddExamDialog(
            exam = examToEdit,
            subjects = subjects,
            onDismiss = { examToEdit = null },
            onSave = { exam ->
                viewModel.updateExamEntry(exam)
                examToEdit = null
            })
    }
}

@Composable
fun ManageClassTestsScreen(viewModel: ScheduleViewModel) {
    val classTests by viewModel.classTestsSorted.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val scheduleEntries by viewModel.allScheduleEntries.collectAsState()
    var showAddCT by remember { mutableStateOf(false) }
    var ctToEdit by remember { mutableStateOf<ClassTestEntry?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                showAddCT = true
            }) { Icon(Icons.Default.Add, "Add Class Test") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Class Test Routine",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(classTests) { (subject, ct) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { ctToEdit = ct },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(subject.name, fontWeight = FontWeight.Bold)
                            Text("Date: ${ct.date}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Time: ${ct.startTime} - ${ct.endTime}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { ctToEdit = ct }) {
                            Icon(
                                Icons.Default.Edit,
                                null,
                                tint = Color.Gray
                            )
                        }
                        IconButton(onClick = { viewModel.deleteClassTestEntry(ct) }) {
                            Icon(
                                Icons.Default.Delete,
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddCT) {
        AddCTDialog(
            subjects = subjects,
            scheduleEntries = scheduleEntries,
            onDismiss = { showAddCT = false },
            onSave = { ct ->
                viewModel.addClassTestEntry(ct)
                showAddCT = false
            })
    }

    if (ctToEdit != null) {
        AddCTDialog(
            ct = ctToEdit,
            subjects = subjects,
            scheduleEntries = scheduleEntries,
            onDismiss = { ctToEdit = null },
            onSave = { ct ->
                viewModel.updateClassTestEntry(ct)
                ctToEdit = null
            })
    }
}

val coursePaletteColors = listOf(
    Color(0xFFE53935), // Red
    Color(0xFFD81B60), // Pink
    Color(0xFF8E24AA), // Purple
    Color(0xFF5E35B1), // Deep Purple
    Color(0xFF3949AB), // Indigo
    Color(0xFF1E88E5), // Blue
    Color(0xFF00897B), // Teal
    Color(0xFF43A047), // Green
    Color(0xFFFDD835), // Amber
    Color(0xFFFB8C00), // Orange
    Color(0xFF6D4C41), // Brown
    Color(0xFF546E7A)  // Slate
)

@Composable
fun AddCourseDialog(
    subject: Subject? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, code: String, color: Int, instructor: String, roomNumber: String, note: String) -> Unit
) {
    var name by remember { mutableStateOf(subject?.name ?: "") }
    var code by remember { mutableStateOf(subject?.code ?: "") }
    var instructor by remember { mutableStateOf(subject?.instructor ?: "") }
    var roomNumber by remember { mutableStateOf(subject?.roomNumber ?: "") }
    var note by remember { mutableStateOf(subject?.note ?: "") }
    var selectedColor by remember {
        mutableStateOf(subject?.color ?: coursePaletteColors[0].toArgb())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (subject == null) "Add New Course" else "Edit Course Details") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code (e.g. CSE 3101)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Course Color Theme:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(coursePaletteColors) { color ->
                        val isSelected = selectedColor == color.toArgb()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedColor = color.toArgb() }
                                .then(
                                    if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text("Instructor Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomNumber,
                    onValueChange = { roomNumber = it },
                    label = { Text("Room Number / Building") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / Tag (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) onSave(
                    name,
                    code,
                    selectedColor,
                    instructor,
                    roomNumber,
                    note
                )
            }) { Text(if (subject == null) "Add Course" else "Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun isValidTime(time: String): Boolean = TimeUtils.isValidTime(time)
fun isValidDate(date: String): Boolean =
    date.matches(Regex("^([0-2]?[0-9]|3[01])-(0?[1-9]|1[0-2])(-(\\d{4}))?$"))

fun formatExamDate(date: String): String {
    val parts = date.split("-")
    if (parts.size < 3) {
        val currentYear = Calendar.getInstance()[Calendar.YEAR]
        return "${parts[0].padStart(2, '0')}-${parts[1].padStart(2, '0')}-$currentYear"
    }
    return date
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryDialog(
    entry: ScheduleEntry? = null,
    subjects: List<Subject>,
    day: String,
    onDismiss: () -> Unit,
    onSave: (ScheduleEntry) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == entry?.subjectId } ?: subjects.firstOrNull())
    }
    var start by remember { mutableStateOf(entry?.startTime ?: "") }
    var end by remember { mutableStateOf(entry?.endTime ?: "") }
    var room by remember { mutableStateOf(entry?.roomNumber ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var startError by remember { mutableStateOf(false) }
    var endError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (entry == null) "Add Class for $day" else "Edit Class") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = if (selectedSubject != null) "${selectedSubject!!.name} (${selectedSubject!!.code})" else "Select Course",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        subjects.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.name} (${s.code})") },
                                onClick = { selectedSubject = s; expanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = start,
                    onValueChange = {
                        start = it; startError = it.isNotEmpty() && !isValidTime(it)
                    },
                    label = { Text("Start (HH:mm)") },
                    isError = startError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it; endError = it.isNotEmpty() && !isValidTime(it) },
                    label = { Text("End (HH:mm)") },
                    isError = endError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValidTime(start) && isValidTime(end)) {
                        val formattedStart = TimeUtils.parseAndFormatTime(start)
                        val formattedEnd = TimeUtils.parseAndFormatTime(end); selectedSubject?.let {
                            onSave(
                                entry?.copy(
                                    subjectId = it.id,
                                    startTime = formattedStart,
                                    endTime = formattedEnd,
                                    roomNumber = room
                                ) ?: ScheduleEntry(
                                    subjectId = it.id,
                                    dayOfWeek = day,
                                    startTime = formattedStart,
                                    endTime = formattedEnd,
                                    roomNumber = room
                                )
                            )
                        }
                    }
                },
                enabled = !startError && !endError && start.isNotBlank() && end.isNotBlank()
            ) { Text(if (entry == null) "Save" else "Update") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExamDialog(
    exam: ExamEntry? = null,
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (ExamEntry) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == exam?.subjectId } ?: subjects.firstOrNull())
    }
    var date by remember { mutableStateOf(exam?.date ?: "") }
    var start by remember { mutableStateOf(exam?.startTime ?: "") }
    var end by remember { mutableStateOf(exam?.endTime ?: "") }
    var room by remember { mutableStateOf(exam?.roomNumber ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var startError by remember { mutableStateOf(false) }
    var endError by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (exam == null) "Add Exam" else "Edit Exam") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = if (selectedSubject != null) "${selectedSubject!!.name} (${selectedSubject!!.code})" else "Select Course",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        subjects.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.name} (${s.code})") },
                                onClick = { selectedSubject = s; expanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it; dateError = it.isNotEmpty() && !isValidDate(it) },
                    label = { Text("Date (dd-MM or dd-MM-yyyy)") },
                    isError = dateError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = {
                        start = it; startError = it.isNotEmpty() && !isValidTime(it)
                    },
                    label = { Text("Start Time (HH:mm)") },
                    isError = startError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it; endError = it.isNotEmpty() && !isValidTime(it) },
                    label = { Text("End Time (HH:mm)") },
                    isError = endError,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValidTime(start) && isValidTime(end) && isValidDate(
                            date
                        )
                    ) {
                        val finalDate = formatExamDate(date)
                        val formattedStart = TimeUtils.parseAndFormatTime(start)
                        val formattedEnd = TimeUtils.parseAndFormatTime(end); selectedSubject?.let {
                            onSave(
                                exam?.copy(
                                    subjectId = it.id,
                                    date = finalDate,
                                    startTime = formattedStart,
                                    endTime = formattedEnd,
                                    roomNumber = room
                                ) ?: ExamEntry(
                                    subjectId = it.id,
                                    date = finalDate,
                                    startTime = formattedStart,
                                    endTime = formattedEnd,
                                    roomNumber = room
                                )
                            )
                        }
                    }
                },
                enabled = !startError && !endError && !dateError && start.isNotBlank() && end.isNotBlank() && date.isNotBlank()
            ) { Text(if (exam == null) "Add Exam" else "Update Exam") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCTDialog(
    ct: ClassTestEntry? = null,
    subjects: List<Subject>,
    scheduleEntries: List<ScheduleEntry>,
    onDismiss: () -> Unit,
    onSave: (ClassTestEntry) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == ct?.subjectId } ?: subjects.firstOrNull())
    }
    var date by remember { mutableStateOf(ct?.date ?: "") }
    var useCustomTime by remember { mutableStateOf(ct != null) }
    var start by remember { mutableStateOf(ct?.startTime ?: "") }
    var end by remember { mutableStateOf(ct?.endTime ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ct == null) "Add Class Test" else "Edit Class Test") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = if (selectedSubject != null) "${selectedSubject!!.name} (${selectedSubject!!.code})" else "Select Course",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        subjects.forEach { s ->
                            DropdownMenuItem(
                                text = { Text("${s.name} (${s.code})") },
                                onClick = { selectedSubject = s; expanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it; dateError = it.isNotEmpty() && !isValidDate(it) },
                    label = { Text("Date (dd-MM-yyyy)") },
                    isError = dateError,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = useCustomTime, onCheckedChange = { useCustomTime = it })
                    Text("Set custom time?")
                }
                if (useCustomTime) {
                    OutlinedTextField(
                        value = start,
                        onValueChange = { start = it },
                        label = { Text("Start Time (HH:mm)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = end,
                        onValueChange = { end = it },
                        label = { Text("End Time (HH:mm)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (isValidDate(date) && selectedSubject != null) {
                    val finalDate = formatExamDate(date)
                    try {
                        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
                        val ctDateObj = sdf.parse(finalDate)!!
                        val dayOfWeek =
                            SimpleDateFormat("EEEE", Locale.US).format(ctDateObj).uppercase()

                        val entryForDay = scheduleEntries.find {
                            it.subjectId == selectedSubject!!.id && it.dayOfWeek.equals(
                                dayOfWeek,
                                ignoreCase = true
                            )
                        }

                        val finalStart =
                            if (useCustomTime && start.isNotBlank()) TimeUtils.parseAndFormatTime(
                                start
                            ) else entryForDay?.startTime ?: ""
                        val finalEnd =
                            if (useCustomTime && end.isNotBlank()) TimeUtils.parseAndFormatTime(end) else entryForDay?.endTime
                                ?: ""

                        onSave(
                            ct?.copy(
                                subjectId = selectedSubject!!.id,
                                date = finalDate,
                                startTime = finalStart,
                                endTime = finalEnd,
                                roomNumber = ""
                            ) ?: ClassTestEntry(
                                subjectId = selectedSubject!!.id,
                                date = finalDate,
                                startTime = finalStart,
                                endTime = finalEnd,
                                roomNumber = ""
                            )
                        )
                    } catch (_: Exception) {
                    }
                }
            }) { Text(if (ct == null) "Add" else "Save") }
        }
    )
}

fun autoFillYear(dueDateStr: String): String {
    val trimmed = dueDateStr.trim()
    if (trimmed.isBlank()) return trimmed

    val currentYear = Calendar.getInstance()[Calendar.YEAR]

    // Matches DD-MM, DD/MM, DD.MM or D-M (e.g., "12-12", "20-12", "5-5")
    val dayMonthRegex = Regex("""^(\d{1,2})[-/. ](\d{1,2})$""")
    val match = dayMonthRegex.matchEntire(trimmed)
    if (match != null) {
        val (day, month) = match.destructured
        val d = day.padStart(2, '0')
        val m = month.padStart(2, '0')
        return "$d-$m-$currentYear"
    }

    return trimmed
}

fun parseDueDateMillis(dueDateStr: String): Long? {
    val trimmed = autoFillYear(dueDateStr).trim()
    if (trimmed.isBlank()) return null

    val formats = listOf(
        SimpleDateFormat("dd-MM-yyyy", Locale.US),
        SimpleDateFormat("d-M-yyyy", Locale.US),
        SimpleDateFormat("yyyy-MM-dd", Locale.US),
        SimpleDateFormat("yyyy-M-d", Locale.US),
        SimpleDateFormat("dd/MM/yyyy", Locale.US),
        SimpleDateFormat("d/M/yyyy", Locale.US),
        SimpleDateFormat("yyyy/MM/dd", Locale.US),
        SimpleDateFormat("dd.MM.yyyy", Locale.US),
        SimpleDateFormat("d.M.yyyy", Locale.US),
        SimpleDateFormat("dd MMM yyyy", Locale.US),
        SimpleDateFormat("MMM dd, yyyy", Locale.US),
        SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US)
    )
    for (fmt in formats) {
        try {
            fmt.isLenient = true
            val date = fmt.parse(trimmed)
            if (date != null) return date.time
        } catch (_: Exception) {
        }
    }
    return null
}

fun getDaysDifference(dueDateStr: String, todayCal: Calendar): Int? {
    val dueMillis = parseDueDateMillis(dueDateStr) ?: return null
    val dueCal = Calendar.getInstance().apply {
        timeInMillis = dueMillis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val todayMidnight = Calendar.getInstance().apply {
        timeInMillis = todayCal.timeInMillis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    val diffMillis = dueCal.timeInMillis - todayMidnight.timeInMillis
    return kotlin.math.round(diffMillis.toDouble() / (1000 * 60 * 60 * 24)).toInt()
}

fun getTaskTierAndPriority(task: AssignmentEntity, todayCal: Calendar): Pair<Int, Int> {
    if (task.isCompleted) return 3 to 0 // Tier 3: Completed

    val daysDiff = getDaysDifference(task.dueDate, todayCal) ?: 0
    val isOverdue = daysDiff < 0
    val daysOverdue = if (isOverdue) -daysDiff else 0

    // Effective priority: if overdue <= 2 days, escalate priority to High (3)
    val effectivePriority = if (isOverdue && daysOverdue <= 2) {
        3 // High
    } else {
        when (task.priority) {
            "High" -> 3
            "Medium" -> 2
            "Low" -> 1
            else -> 1
        }
    }

    val tier = if (isOverdue) 2 else 1 // Tier 1: Active, Tier 2: Overdue
    return tier to effectivePriority
}

@Composable
fun ManageAssignmentsScreen(viewModel: ScheduleViewModel) {
    val assignments by viewModel.assignments.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTypeFilter by remember { mutableStateOf("All") }

    val todayCal = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
    }

    val sortedAssignments = remember(assignments, selectedTypeFilter, todayCal) {
        assignments
            .filter { item ->
                when (selectedTypeFilter) {
                    "Assignments" -> item.type == "Assignment"
                    "Projects" -> item.type == "Project"
                    "Quizzes" -> item.type == "Quiz"
                    else -> true
                }
            }
            .sortedWith(
                compareBy<AssignmentEntity> { getTaskTierAndPriority(it, todayCal).first } // Tier 1 -> Tier 2 -> Tier 3
                    .thenByDescending { getTaskTierAndPriority(it, todayCal).second } // High -> Medium -> Low
                    .thenBy { parseDueDateMillis(it.dueDate) }
            )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, "Add Task / Deadline", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
//            item {
//                Column(modifier = Modifier.padding(top = 1.dp, bottom = 2.dp)) {
//                    Text(
//                        "Assignments, Projects & Quizzes",
//                        style = MaterialTheme.typography.titleMedium,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }

            item {
                TaskSummaryCard(assignments = assignments)
            }

            item {
                TaskFilterRow(
                    selectedType = selectedTypeFilter,
                    onSelectType = { selectedTypeFilter = it }
                )
            }

            if (sortedAssignments.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "No upcoming tasks found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Tap + to add an assignment, project deadline, or quiz",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            } else {
                items(sortedAssignments, key = { it.id }) { assignment ->
                    AssignmentCard(
                        assignment = assignment,
                        subjects = subjects,
                        onToggleComplete = { viewModel.toggleAssignmentComplete(it) },
                        onUpdate = { viewModel.updateAssignment(it) },
                        onDelete = { viewModel.deleteAssignment(it) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddAssignmentDialog(
            subjects = subjects,
            onDismiss = { showAddDialog = false },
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
                showAddDialog = false
            }
        )
    }
}

@Composable
fun TaskSummaryCard(assignments: List<AssignmentEntity>) {
    val pendingCount = assignments.count { !it.isCompleted }
    val highPriorityCount = assignments.count { !it.isCompleted && it.priority == "High" }
    val completedCount = assignments.count { it.isCompleted }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$pendingCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Pending", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$highPriorityCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFE53935))
                Text("High Priority 🔴", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$completedCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                Text("Done", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            }
        }
    }
}

@Composable
fun TaskFilterRow(
    selectedType: String,
    onSelectType: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("All", "Assignments", "Projects", "Quizzes").forEach { label ->
            val isSelected = selectedType == label
            FilterChip(
                selected = isSelected,
                onClick = { onSelectType(label) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}

@Composable
fun AssignmentCard(
    assignment: AssignmentEntity,
    subjects: List<Subject>,
    onToggleComplete: (AssignmentEntity) -> Unit,
    onUpdate: (AssignmentEntity) -> Unit,
    onDelete: (AssignmentEntity) -> Unit
) {
    val daysDiff = remember(assignment.dueDate) {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        getDaysDifference(assignment.dueDate, todayCal)
    }
    val isOverdue = !assignment.isCompleted && daysDiff != null && daysDiff < 0
    val daysOverdue = if (isOverdue) -(daysDiff ?: 0) else 0

    // Effective priority
    val effectivePriorityStr = if (isOverdue && daysOverdue <= 2) "High" else assignment.priority
    val priorityColor = when (effectivePriorityStr) {
        "High" -> Color(0xFFE53935)
        "Medium" -> Color(0xFFFB8C00)
        else -> Color(0xFF43A047)
    }

    val typeIcon = when (assignment.type) {
        "Project" -> "🚀"
        "Quiz" -> "⏱️"
        else -> "📝"
    }

    val matchedSubject = subjects.find { it.code.equals(assignment.courseCode, ignoreCase = true) }
    val mainHeaderTitle = if (assignment.courseCode.isNotBlank()) {
        matchedSubject?.let { "${it.name} (${it.code})" } ?: assignment.courseCode
    } else {
        assignment.title.ifBlank { "Untitled Task" }
    }

    var showDetailDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDetailDialog = true },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Row 1: Full width main title/course name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$typeIcon $mainHeaderTitle",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (assignment.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Metadata, status sign, type, priority, and delete action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Status / Remaining / Overdue indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        assignment.isCompleted -> {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "Completed",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16A34A)
                            )
                        }
                        isOverdue -> {
                            Text(
                                "🔴 OVERDUE",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(14.dp)
                            )
                            val statusText = when {
                                daysDiff == null -> "Due: ${assignment.dueDate}"
                                daysDiff == 0 -> "Due today"
                                daysDiff > 0 -> "remain ${daysDiff}d"
                                else -> "🔴 OVERDUE"
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Right group: Type tag, Priority dot, and Delete action
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color(0xFFEDE9FE),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = assignment.type,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7C3AED),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(priorityColor)
                        )
                        Text(
                            text = effectivePriorityStr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { onDelete(assignment) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDetailDialog) {
        TaskDetailDialog(
            assignment = assignment,
            matchedSubject = matchedSubject,
            onDismiss = { showDetailDialog = false },
            onToggleComplete = {
                onToggleComplete(assignment)
                showDetailDialog = false
            },
            onUpdate = { updated ->
                onUpdate(updated)
            }
        )
    }
}

@Composable
fun TaskDetailDialog(
    assignment: AssignmentEntity,
    matchedSubject: Subject?,
    onDismiss: () -> Unit,
    onToggleComplete: () -> Unit,
    onUpdate: (AssignmentEntity) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val topHeader = if (assignment.courseCode.isNotBlank()) {
        matchedSubject?.let { "${it.name} (${it.code})" } ?: assignment.courseCode
    } else {
        assignment.title.ifBlank { "Untitled Task" }
    }

    val subHeader = if (assignment.courseCode.isNotBlank() && assignment.title.isNotBlank()) {
        assignment.title
    } else null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = topHeader,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (subHeader != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Type: ${assignment.type}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                val dueStr = if (assignment.time.isNotBlank()) {
                    "Due: ${assignment.dueDate} at ${assignment.time}"
                } else {
                    "Due: ${assignment.dueDate}"
                }
                Text(dueStr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                Text("Priority: ${assignment.priority}", style = MaterialTheme.typography.bodyMedium)

                HorizontalDivider()

                Text("Note / Details:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                if (assignment.note.isNotBlank()) {
                    Text(
                        text = assignment.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "No additional note provided.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showEditDialog = true }) {
                    Text("Edit")
                }
                Button(onClick = onToggleComplete) {
                    Text(if (assignment.isCompleted) "Mark Incomplete" else "Complete")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )

    if (showEditDialog) {
        EditTaskDialog(
            assignment = assignment,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onUpdate(updated)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun EditTaskDialog(
    assignment: AssignmentEntity,
    onDismiss: () -> Unit,
    onSave: (AssignmentEntity) -> Unit
) {
    var dueDate by remember { mutableStateOf(assignment.dueDate) }
    var time by remember { mutableStateOf(assignment.time) }
    var note by remember { mutableStateOf(assignment.note) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Task / Note") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (DD-MM-YYYY)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (e.g. 14:30 or 1430)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val formattedTime = TimeUtils.parseAndFormatTime(time)
                    val finalDueDate = autoFillYear(dueDate)
                    onSave(
                        assignment.copy(
                            dueDate = finalDueDate,
                            time = formattedTime,
                            note = note
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddAssignmentDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onSave: (title: String, dueDate: String, priority: String, courseCode: String, type: String, time: String, note: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var type by remember { mutableStateOf("Assignment") }
    var time by remember { mutableStateOf("") }
    var addNote by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    var expandedPriority by remember { mutableStateOf(false) }
    var expandedType by remember { mutableStateOf(false) }
    var expandedCourse by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Task ") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedCourse = true },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        val displayText = selectedSubject?.let { "${it.name} (${it.code})" } ?: "Select Course (General / None)"
                        Text(displayText, style = MaterialTheme.typography.bodyMedium)
                    }
                    DropdownMenu(
                        expanded = expandedCourse,
                        onDismissRequest = { expandedCourse = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("No Course (General)") },
                            onClick = {
                                selectedSubject = null
                                expandedCourse = false
                            }
                        )
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text("${subject.name} (${subject.code})") },
                                onClick = {
                                    selectedSubject = subject
                                    expandedCourse = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Topic (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandedType = true },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Type: $type", style = MaterialTheme.typography.labelMedium)
                        }
                        DropdownMenu(
                            expanded = expandedType,
                            onDismissRequest = { expandedType = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("📝 Assignment") },
                                onClick = { type = "Assignment"; expandedType = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🚀 Project") },
                                onClick = { type = "Project"; expandedType = false }
                            )
                            DropdownMenuItem(
                                text = { Text("⏱️ Quiz") },
                                onClick = { type = "Quiz"; expandedType = false }
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { expandedPriority = true },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Priority: $priority", style = MaterialTheme.typography.labelMedium)
                        }
                        DropdownMenu(
                            expanded = expandedPriority,
                            onDismissRequest = { expandedPriority = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("🔴 High") },
                                onClick = { priority = "High"; expandedPriority = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🟠 Medium") },
                                onClick = { priority = "Medium"; expandedPriority = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🟢 Low") },
                                onClick = { priority = "Low"; expandedPriority = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date (DD-MM-YYYY)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Time (Optional, e.g. 14:30)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = addNote,
                        onCheckedChange = { addNote = it }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Add Note", style = MaterialTheme.typography.bodyMedium)
                }

                if (addNote) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note details...") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (dueDate.isNotBlank()) {
                        val courseCodeVal = selectedSubject?.code ?: ""
                        val formattedTime = TimeUtils.parseAndFormatTime(time)
                        val finalDueDate = autoFillYear(dueDate)
                        onSave(title, finalDueDate, priority, courseCodeVal, type, formattedTime, note)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


