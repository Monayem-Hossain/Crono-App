# Crono ⏱️ - Academic Schedule & Routine Manager (v5.6)

[![Android Platform](https://img.shields.io/badge/Platform-Android-green.svg?style=flat-square&logo=android)](https://www.android.com)
[![Version](https://img.shields.io/badge/Version-5.6-blue.svg?style=flat-square)](https://github.com/Monayem-Hossain/Crono-App)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-brightgreen.svg?style=flat-square)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-34%20(Android%2014)-blue.svg?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Storage-Room%202.8.5-red.svg?style=flat-square)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

**Crono** is a modern, native Android application built with **Jetpack Compose**, **Material 3**, and **Room Database** designed to help students seamlessly manage their weekly class routines, upcoming exams, class tests (CTs), assignments, and notes.

---

## 🌟 Core Features (v5.6)

### 🏠 Home Screen Dashboard
- **Top Assessment Cards**:
  - Split or full-width upcoming **CT & Exam** cards featuring remaining days countdown (`3d`, `1d`, `Today`) and exam time (`12:00 - 14:00`).
  - Displays course titles cleanly without course code clutter.
  - Tapping the **CT** card opens a popup displaying all upcoming class tests.
  - Tapping the **Exam** card triggers no popup, preventing accidental modal overlays.
- **Exam Routine & Schedule Views**:
  - Seamless toggle between regular **Class Schedule** and **Exam Routine** mode.
  - Selected schedule mode persists across app restarts via `SharedPreferences`.
  - Tapping any course card in the Exam Routine opens course-specific details (Course Code, Instructor, Room, Note).
- **Streamlined Home UX**:
  - Cleaned-up layout without clutter (no Home add-task FAB).

### 📋 Tasks & Deadline Hub
- **Flexible Task Entry**:
  - Supports tasks with optional title/topic or course-linked tasks (which automatically display full course names as headers).
  - Categorization into **Assignments**, **Projects**, and **Presentations**.
- **Slim Two-Row Card Design**:
  - Compact two-row card displaying status icon, remaining time, type tag, and priority dot.
- **Live Due Date & Overdue Logic**:
  - Evaluates task due dates dynamically on recomposition (`remain Xd`, `Due today`, `🔴 OVERDUE`).
  - Auto-fills current year when entering partial dates (e.g., `12-12` -> `12-12-2025`).
- **3-Tier Smart Priority Ordering**:
  - Automatically sorts tasks into Tier 1 (Active/Remaining), Tier 2 (Overdue/Incomplete), and Tier 3 (Completed).
  - Automatically escalates priority of overdue tasks (<= 2 days overdue) to High priority.
- **Interactive Detail Popup**:
  - Tapping any task card opens a detailed view with quick **Edit** and **Complete** buttons.

### ℹ️ Redesigned About Screen & Action Hub
- **Clean Header**:
  - Minimalist top layout featuring only the app logo, app name (**Crono**), and version pill (**Version 5.6**).
- **Slim Navigation Cards**:
  1. **Developer Profile & Support**: Dedicated screen displaying developer info (Monayem Hossain), **GitHub**, **Email**, and **LinkedIn** action buttons, plus **Support & Feedback** controls (Report Bug / Feature Request, Share App, Rate on GitHub).
  2. **Theme Customization**: Tailor **Theme Mode** (`Dark`, `White`/`Light`, `Device`/System) and **Theme Palette Style** (`Material 3`, `Neumorph`, `Cyberpunk Neon`, etc.), persisted via `ThemeManager`.
  3. **Data Import / Export**: Dual-format JSON backup and restore suite (see details below).
  4. **Privacy Policy & Legal Info**: Details 100% local database storage and open-source license information.

---

## 🔄 Dual-Format Data Import & Export

Crono v5.6 features a powerful data transfer engine supporting two JSON formats:

1. **Full Backup JSON**:
   - Serializes the entire app database (`schedules`, `subjects`, `scheduleEntries`, `examEntries`, `classTestEntries`, `assignments`, `notes`) into a single versioned backup file.
   - Features **Copy JSON** (copies to clipboard) and **Share / Save JSON** (Android share sheet) actions.
   - Prompts a confirmation dialog before restoring data.

2. **Section Schedule JSON**:
   - Imports section schedule JSON files (e.g. `{"section_62_D": { "courses": [...], "routine": [...] }}`).
   - Automatically maps section keys into course `note` fields and imports routine entries into the schedule, avoiding duplicate entries on re-import.

---

## 🛠️ Tech Stack & Architecture

Crono follows modern Android development standards using the **MVVM (Model-View-ViewModel)** pattern with Kotlin Coroutines and `StateFlow`.

- **Language**: Kotlin 2.2.10
- **UI Framework**: Jetpack Compose + Material 3
- **Database**: Room Database 2.8.5 with KSP 2.3.6
- **Architecture**: MVVM with `StateFlow` reactive streams
- **Preferences**: SharedPreferences for persistent theme and view settings
- **Build System**: Gradle AGP 9.4.1 using Kotlin DSL

---

## 📁 Project Structure

```text
com.monayem.crono
├── CronoApp.kt                   # Application entry point
├── MainActivity.kt               # Dashboard, Home screen, Timetable, About screen & Dialogs
├── SecondActivity.kt             # Management hub for Tasks, Courses, Exams & CTs
│
├── data/                         # Persistence & Data Layer
│   ├── AppDatabase.kt            # Room Database singleton
│   ├── ScheduleDao.kt            # Data Access Object for Room queries
│   ├── Subject.kt                # Course/Subject Entity
│   ├── ScheduleEntry.kt          # Timetable Slot Entity
│   ├── ClassTestEntry.kt         # Class Test Entity
│   ├── ExamEntry.kt              # Exam Entry Entity
│   ├── AssignmentEntity.kt       # Task/Assignment Entity
│   ├── NoteEntity.kt             # Note Entity
│   ├── JsonImportExportManager.kt# Dual-format JSON Backup/Restore Engine
│   └── TimeUtils.kt              # Date and time formatting helpers
│
└── ui/                           # UI & Theme Layer
    ├── schedule/
    │   └── ScheduleViewModel.kt  # ViewModel managing app state & database flows
    └── theme/
        ├── Color.kt              # Theme color palettes
        ├── Theme.kt              # Material 3 Theme setup
        └── ThemeManager.kt       # Theme mode & style persistence
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Koala / Ladybug or newer
- **JDK**: JDK 17+
- **Android SDK**: API Level 34 (Android 14)
- **Min SDK**: API Level 24 (Android 7.0)

### Installation & Build

1. **Clone the repository**:
   ```bash
   git clone https://github.com/Monayem-Hossain/Crono-App.git
   cd Crono-App
   ```

2. **Build debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```

3. **Run Unit Tests**:
   ```bash
   ./gradlew test
   ```

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.

----

## 🤖 Acknowledgements

**Crono** was fully architected, designed, and manually tested by **Monayem Hossain**, with **Google Gemini** acting as the coding partner to implement the logic and features.

---
- **GitHub**: [@Monayem-Hossain](https://github.com/Monayem-Hossain)
- **LinkedIn**: [Monayem Hossain](https://www.linkedin.com/in/monayem-hossain-235699243)
- **Email**: `monayamhossain2018@gmail.com`
