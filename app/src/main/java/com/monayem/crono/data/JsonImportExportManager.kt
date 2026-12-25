package com.monayem.crono.data

import com.monayem.crono.ui.schedule.ScheduleViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

object JsonImportExportManager {

    suspend fun createBackupJson(
        subjects: List<Subject>,
        allEntries: List<ScheduleEntry>,
        exams: List<ExamEntry>,
        classTests: List<ClassTestEntry>,
        assignments: List<AssignmentEntity>,
        notes: List<NoteEntity>
    ): String = withContext(Dispatchers.Default) {
        val root = JSONObject()
        root.put("version", "5.6")
        root.put("timestamp", System.currentTimeMillis())

        // Subjects
        val subjectsArray = JSONArray()
        subjects.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("scheduleId", s.scheduleId)
            obj.put("name", s.name)
            obj.put("code", s.code)
            obj.put("color", s.color)
            obj.put("instructor", s.instructor)
            obj.put("roomNumber", s.roomNumber)
            obj.put("note", s.note)
            obj.put("presentCount", s.presentCount)
            obj.put("absentCount", s.absentCount)
            subjectsArray.put(obj)
        }
        root.put("subjects", subjectsArray)

        // Schedule entries
        val entriesArray = JSONArray()
        allEntries.forEach { e ->
            val obj = JSONObject()
            obj.put("id", e.id)
            obj.put("subjectId", e.subjectId)
            obj.put("dayOfWeek", e.dayOfWeek)
            obj.put("startTime", e.startTime)
            obj.put("endTime", e.endTime)
            obj.put("roomNumber", e.roomNumber)
            entriesArray.put(obj)
        }
        root.put("scheduleEntries", entriesArray)

        // Exams
        val examsArray = JSONArray()
        exams.forEach { ex ->
            val obj = JSONObject()
            obj.put("id", ex.id)
            obj.put("subjectId", ex.subjectId)
            obj.put("date", ex.date)
            obj.put("startTime", ex.startTime)
            obj.put("endTime", ex.endTime)
            obj.put("roomNumber", ex.roomNumber)
            examsArray.put(obj)
        }
        root.put("examEntries", examsArray)

        // Class tests
        val ctArray = JSONArray()
        classTests.forEach { ct ->
            val obj = JSONObject()
            obj.put("id", ct.id)
            obj.put("subjectId", ct.subjectId)
            obj.put("date", ct.date)
            obj.put("startTime", ct.startTime)
            obj.put("endTime", ct.endTime)
            obj.put("roomNumber", ct.roomNumber)
            obj.put("isConfirmed", ct.isConfirmed)
            ctArray.put(obj)
        }
        root.put("classTestEntries", ctArray)

        // Assignments
        val assignmentsArray = JSONArray()
        assignments.forEach { a ->
            val obj = JSONObject()
            obj.put("id", a.id)
            obj.put("title", a.title)
            obj.put("dueDate", a.dueDate)
            obj.put("priority", a.priority)
            obj.put("isCompleted", a.isCompleted)
            obj.put("courseCode", a.courseCode)
            obj.put("type", a.type)
            obj.put("time", a.time)
            obj.put("note", a.note)
            assignmentsArray.put(obj)
        }
        root.put("assignments", assignmentsArray)

        // Notes
        val notesArray = JSONArray()
        notes.forEach { n ->
            val obj = JSONObject()
            obj.put("id", n.id)
            obj.put("subjectId", n.subjectId ?: -1)
            obj.put("title", n.title)
            obj.put("content", n.content)
            obj.put("timestamp", n.timestamp)
            notesArray.put(obj)
        }
        root.put("notes", notesArray)

        root.toString(2)
    }

    sealed class ImportResult {
        data class FullBackupSuccess(val countSummary: String) : ImportResult()
        data class SectionScheduleSuccess(val sectionName: String, val coursesImported: Int, val entriesImported: Int) : ImportResult()
        data class Error(val message: String) : ImportResult()
    }

    suspend fun processImportJson(
        jsonString: String,
        viewModel: ScheduleViewModel,
        currentScheduleId: Int
    ): ImportResult = withContext(Dispatchers.IO) {
        val trimmed = jsonString.trim()
        if (trimmed.isEmpty()) return@withContext ImportResult.Error("JSON input is empty.")

        try {
            val jsonObject = JSONObject(trimmed)

            // Format 1: Full Backup JSON
            if (jsonObject.has("version") || jsonObject.has("subjects")) {
                val subjectsArr = jsonObject.optJSONArray("subjects") ?: JSONArray()
                val entriesArr = jsonObject.optJSONArray("scheduleEntries") ?: JSONArray()
                val examsArr = jsonObject.optJSONArray("examEntries") ?: JSONArray()
                val ctArr = jsonObject.optJSONArray("classTestEntries") ?: JSONArray()
                val assignmentsArr = jsonObject.optJSONArray("assignments") ?: JSONArray()
                val notesArr = jsonObject.optJSONArray("notes") ?: JSONArray()

                val idMap = mutableMapOf<Int, Int>()

                for (i in 0 until subjectsArr.length()) {
                    val obj = subjectsArr.getJSONObject(i)
                    val oldId = obj.optInt("id", -1)
                    val newSubject = Subject(
                        scheduleId = currentScheduleId,
                        name = obj.optString("name", "Untitled Course"),
                        code = obj.optString("code", ""),
                        color = obj.optInt("color", 0xFF3D5A80.toInt()),
                        instructor = obj.optString("instructor", ""),
                        roomNumber = obj.optString("roomNumber", ""),
                        note = obj.optString("note", ""),
                        presentCount = obj.optInt("presentCount", 0),
                        absentCount = obj.optInt("absentCount", 0)
                    )
                    val newId = viewModel.insertSubjectSync(newSubject).toInt()
                    if (oldId != -1 && newId != -1) {
                        idMap[oldId] = newId
                    }
                }

                for (i in 0 until entriesArr.length()) {
                    val obj = entriesArr.getJSONObject(i)
                    val oldSubId = obj.optInt("subjectId", -1)
                    val mappedSubId = idMap[oldSubId] ?: continue
                    val entry = ScheduleEntry(
                        subjectId = mappedSubId,
                        dayOfWeek = obj.optString("dayOfWeek", "MONDAY"),
                        startTime = obj.optString("startTime", "09:00"),
                        endTime = obj.optString("endTime", "10:00"),
                        roomNumber = obj.optString("roomNumber", "")
                    )
                    viewModel.addScheduleEntry(entry)
                }

                for (i in 0 until examsArr.length()) {
                    val obj = examsArr.getJSONObject(i)
                    val oldSubId = obj.optInt("subjectId", -1)
                    val mappedSubId = idMap[oldSubId] ?: continue
                    val exam = ExamEntry(
                        subjectId = mappedSubId,
                        date = obj.optString("date", ""),
                        startTime = obj.optString("startTime", ""),
                        endTime = obj.optString("endTime", ""),
                        roomNumber = obj.optString("roomNumber", "")
                    )
                    viewModel.addExamEntry(exam)
                }

                for (i in 0 until ctArr.length()) {
                    val obj = ctArr.getJSONObject(i)
                    val oldSubId = obj.optInt("subjectId", -1)
                    val mappedSubId = idMap[oldSubId] ?: continue
                    val ct = ClassTestEntry(
                        subjectId = mappedSubId,
                        date = obj.optString("date", ""),
                        startTime = obj.optString("startTime", ""),
                        endTime = obj.optString("endTime", ""),
                        roomNumber = obj.optString("roomNumber", ""),
                        isConfirmed = obj.optBoolean("isConfirmed", false)
                    )
                    viewModel.addClassTestEntry(ct)
                }

                for (i in 0 until assignmentsArr.length()) {
                    val obj = assignmentsArr.getJSONObject(i)
                    val assignment = AssignmentEntity(
                        title = obj.optString("title", ""),
                        dueDate = obj.optString("dueDate", ""),
                        priority = obj.optString("priority", "Medium"),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        courseCode = obj.optString("courseCode", ""),
                        type = obj.optString("type", "Assignment"),
                        time = obj.optString("time", ""),
                        note = obj.optString("note", "")
                    )
                    viewModel.addAssignment(assignment)
                }

                for (i in 0 until notesArr.length()) {
                    val obj = notesArr.getJSONObject(i)
                    val oldSubId = obj.optInt("subjectId", -1)
                    val mappedSubId = if (oldSubId != -1) idMap[oldSubId] else null
                    val note = NoteEntity(
                        subjectId = mappedSubId,
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                    viewModel.addNote(note)
                }

                return@withContext ImportResult.FullBackupSuccess(
                    "${subjectsArr.length()} courses, ${entriesArr.length()} routine entries, ${assignmentsArr.length()} tasks imported."
                )
            }

            // Format 2: Section Schedule JSON
            val keys = jsonObject.keys()
            if (keys.hasNext()) {
                val sectionKey = keys.next()
                val sectionObj = jsonObject.optJSONObject(sectionKey)
                    ?: return@withContext ImportResult.Error("Key '$sectionKey' does not contain a valid section object.")

                val coursesArr = sectionObj.optJSONArray("courses") ?: JSONArray()
                val routineArr = sectionObj.optJSONArray("routine") ?: JSONArray()

                val existingSubjects = viewModel.getSubjectsSync(currentScheduleId)
                val subjectMap = existingSubjects.associateBy { it.code.trim().uppercase() }.toMutableMap()

                var coursesImported = 0
                var entriesImported = 0

                val defaultColors = listOf(
                    0xFF3D5A80.toInt(), 0xFF98C1D9.toInt(), 0xFFEE6C4D.toInt(),
                    0xFF293241.toInt(), 0xFF16A34A.toInt(), 0xFF8B5CF6.toInt()
                )

                // Process courses
                for (i in 0 until coursesArr.length()) {
                    val code = coursesArr.getString(i).trim()
                    val upperCode = code.uppercase()
                    var subject = subjectMap[upperCode]
                    if (subject == null) {
                        val color = defaultColors[i % defaultColors.size]
                        val newSubject = Subject(
                            scheduleId = currentScheduleId,
                            name = code,
                            code = code,
                            color = color,
                            note = sectionKey
                        )
                        val insertedId = viewModel.insertSubjectSync(newSubject).toInt()
                        subject = newSubject.copy(id = insertedId)
                        subjectMap[upperCode] = subject
                        coursesImported++
                    } else {
                        if (!subject.note.contains(sectionKey, ignoreCase = true)) {
                            val newNote = if (subject.note.isBlank()) sectionKey else "${subject.note} | $sectionKey"
                            val updatedSubject = subject.copy(note = newNote)
                            viewModel.updateSubjectSync(updatedSubject)
                            subjectMap[upperCode] = updatedSubject
                        }
                    }
                }

                val existingEntries = viewModel.getAllScheduleEntriesSync()

                // Process routine entries
                for (i in 0 until routineArr.length()) {
                    val entryObj = routineArr.getJSONObject(i)
                    val code = entryObj.optString("course_code", "").trim()
                    val dayRaw = entryObj.optString("day", "").trim()
                    val timeRaw = entryObj.optString("time", "").trim()
                    val initials = entryObj.optString("instructor_initials", "").trim()

                    val mappedDay = mapDayOfWeek(dayRaw)
                    val (startTime, endTime) = parseStartAndEndTime(timeRaw)

                    val upperCode = code.uppercase()
                    var subject = subjectMap[upperCode]
                    if (subject == null && code.isNotBlank()) {
                        val color = defaultColors[subjectMap.size % defaultColors.size]
                        val newSubject = Subject(
                            scheduleId = currentScheduleId,
                            name = code,
                            code = code,
                            color = color,
                            instructor = initials,
                            note = sectionKey
                        )
                        val insertedId = viewModel.insertSubjectSync(newSubject).toInt()
                        subject = newSubject.copy(id = insertedId)
                        subjectMap[upperCode] = subject
                        coursesImported++
                    } else if (subject != null && initials.isNotBlank() && subject.instructor.isBlank()) {
                        val updated = subject.copy(instructor = initials)
                        viewModel.updateSubjectSync(updated)
                        subjectMap[upperCode] = updated
                        subject = updated
                    }

                    if (subject != null) {
                        val duplicate = existingEntries.any { ex ->
                            ex.subjectId == subject.id &&
                                    ex.dayOfWeek.equals(mappedDay, ignoreCase = true) &&
                                    ex.startTime == startTime &&
                                    ex.endTime == endTime
                        }

                        if (!duplicate) {
                            val newEntry = ScheduleEntry(
                                subjectId = subject.id,
                                dayOfWeek = mappedDay,
                                startTime = startTime,
                                endTime = endTime,
                                roomNumber = ""
                            )
                            viewModel.addScheduleEntrySync(newEntry)
                            entriesImported++
                        }
                    }
                }

                return@withContext ImportResult.SectionScheduleSuccess(
                    sectionName = sectionKey,
                    coursesImported = coursesImported,
                    entriesImported = entriesImported
                )
            }

            ImportResult.Error("Unrecognized JSON format.")
        } catch (e: Exception) {
            ImportResult.Error("Parse error: ${e.localizedMessage ?: "Invalid JSON formatting."}")
        }
    }

    private fun mapDayOfWeek(dayRaw: String): String {
        return when (dayRaw.trim().lowercase(Locale.US)) {
            "sat", "saturday" -> "SATURDAY"
            "sun", "sunday" -> "SUNDAY"
            "mon", "monday" -> "MONDAY"
            "tue", "tuesday" -> "TUESDAY"
            "wed", "wednesday" -> "WEDNESDAY"
            "thu", "thursday" -> "THURSDAY"
            "fri", "friday" -> "FRIDAY"
            else -> dayRaw.trim().uppercase(Locale.US)
        }
    }

    private fun parseStartAndEndTime(timeRaw: String): Pair<String, String> {
        val parts = timeRaw.split("-", "to").map { it.trim() }
        if (parts.size >= 2) {
            return parts[0] to parts[1]
        }
        return timeRaw to ""
    }
}
