# StudyFlow — Homework Tracker

**StudyFlow** is an Android homework-tracking app written in Java (`com.example.studyflow`, `minSdk = 24`, `targetSdk = 37`, Java 11). Users can add school tasks with a subject, priority, importance flag, due date, and optional reminder time, filter tasks by subject, mark tasks as important or completed, inspect task details, and receive both immediate and timed notifications with an animated edge-glow overlay.

---

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/studyflow/
│   ├── MainActivity.java           # Main task list, subject filter, permissions, edge glow
│   ├── AddTaskActivity.java        # Form for creating a task + date/time pickers
│   ├── TaskDetailActivity.java     # Displays full details and status of a selected task
│   ├── Task.java                   # Serializable task model
│   ├── TaskAdapter.java            # RecyclerView adapter & TaskViewHolder
│   ├── NotificationHelper.java     # Notification channel, immediate alerts & AlarmManager reminders
│   ├── TaskReminderReceiver.java   # BroadcastReceiver triggered by AlarmManager for timed reminders
│   └── EdgeGlowView.java           # Custom animated edge-glow overlay (inspired by RobniSij)
└── res/
    ├── drawable/
    │   └── glow_button.xml         # 3-layer halo + gradient button background
    ├── layout/
    │   ├── activity_main.xml       # FrameLayout with main UI + EdgeGlowView overlay
    │   ├── activity_add_task.xml   # Scrollable task creation form
    │   ├── activity_task_detail.xml# Task detail screen
    │   └── item_task.xml           # Single task row for RecyclerView
    └── values/
        ├── colors.xml              # Dark theme palette
        ├── strings.xml             # All UI strings, formats, and subjects array
        └── themes.xml              # Material3 dark theme (NoActionBar)
```

---

## School Project Elements Covered

| Required Element | Implementation in StudyFlow |
|---|---|
| **Button + `setOnClickListener`** | `btnAddTask` in `MainActivity`; `btnDate`, `btnTime`, `btnSave` in `AddTaskActivity`; `btnDetails` in `TaskAdapter` |
| **Activity** | `MainActivity`, `AddTaskActivity`, `TaskDetailActivity` (declared in `AndroidManifest.xml`) |
| **Layouts** | `FrameLayout`, `LinearLayout`, `ScrollView` across 4 XML layout files (`activity_main`, `activity_add_task`, `activity_task_detail`, `item_task`) |
| **Spinner** | `spinnerSubjects` in `MainActivity` (filters list by subject); `spinnerSubject` in `AddTaskActivity` (selects task subject) |
| **CheckBox** | `checkImportant` in `AddTaskActivity`; `checkTaskImportant` and `checkTaskCompleted` in `item_task.xml` / `TaskAdapter` |
| **RecyclerView + Adapter** | `recyclerTasks` with `LinearLayoutManager` in `MainActivity` and `TaskAdapter` + `TaskViewHolder` |
| **Toast + `strings.xml`** | `Toast.makeText(...)` on task save/add, past reminder validation, and denied permission; all labels, formats, and `subjects` array in `strings.xml` |
| **Notifications & Timed Reminders** | `NotificationHelper` + `TaskReminderReceiver` + `POST_NOTIFICATIONS` runtime permission in `MainActivity` |
| **Glow effect** | `EdgeGlowView` (animated traveling radial bloom around screen edges) + `glow_button.xml` (layered outer halo) |
| **Date picker (& Time picker)** | `DatePickerDialog` (`showDatePicker()`) and `TimePickerDialog` (`showTimePicker()`) in `AddTaskActivity` |

---

## Classes & Responsibilities

### 1. `Task.java` (Data Model)
* Implements `Serializable` so a `Task` object can be passed between `AddTaskActivity` -> `MainActivity` -> `TaskDetailActivity` inside an `Intent`.
* Immutable (`final`) fields: `name`, `description`, `subject`, `priority`, `date`, `reminderTimeMillis` (`-1L` if no reminder is set).
* Mutable fields: `important` and `completed` (updated directly from list checkboxes).

### 2. `MainActivity.java` (Home Screen)
* Initializes notifications (`NotificationHelper.createChannel(this)`) and requests `Manifest.permission.POST_NOTIFICATIONS` on Android 13+ (`API 33+`) using `ActivityResultContracts.RequestPermission`.
* Populates `spinnerSubjects` using `R.string.all_subjects` + `R.array.subjects` from `strings.xml`.
* Launches `AddTaskActivity` via `ActivityResultContracts.StartActivityForResult` and handles the returned `Task` in `onTaskCreated(Task)`:
  * Adds the task to `allTasks` and refreshes `visibleTasks` in `filterTasks()`.
  * Replays the screen edge glow (`edgeGlow.play()`).
  * Shows an immediate notification (`NotificationHelper.showTaskAdded`) and, if `reminderTimeMillis` is in the future, schedules a timed reminder (`NotificationHelper.scheduleReminder`).

### 3. `AddTaskActivity.java` (Create Task Form)
* Uses `ArrayAdapter.createFromResource(this, R.array.subjects, ...)` to bind subjects to `spinnerSubject`.
* `showDatePicker()`: Opens `DatePickerDialog`, updates `dueCalendar` (year, month, day) and `btnDate` text.
* `showTimePicker()`: Opens `TimePickerDialog` (24-hour mode), sets hour/minute on `dueCalendar` (with seconds/millis zeroed), marks `hasReminderTime = true`, and updates `btnTime`.
* `saveTask()`:
  * Validates non-empty task name (`editTaskName.setError(...)`).
  * Validates that a chosen reminder timestamp is in the future.
  * Reads priority from `radioPriority` via `getSelectedPriority()`.
  * Packages a `Task` into an `Intent`, calls `setResult(RESULT_OK, result)`, shows a `Toast`, and closes with `finish()`.

### 4. `TaskAdapter.java` (List Adapter)
* Extends `RecyclerView.Adapter<TaskAdapter.TaskViewHolder>`.
* Inflates `item_task.xml` in `onCreateViewHolder` and binds task data in `onBindViewHolder`.
* Clears old `OnCheckedChangeListener`s before calling `setChecked(...)` so recycled views do not trigger stale state updates.
* Opens `TaskDetailActivity` when `btnDetails` is clicked, passing the clicked `Task` via `Intent`.

### 5. `TaskDetailActivity.java` (Detail View)
* Extracts `Task` using `IntentCompat.getSerializableExtra(getIntent(), "task", Task.class)`.
* Displays name, description (with `R.string.no_description` fallback when empty), subject, priority, due date, and computed status (`Opravljeno`, `Pomembna naloga`, or `V teku`).

### 6. `NotificationHelper.java` & `TaskReminderReceiver.java` (Notifications)
* `createChannel(Context)`: Registers `NotificationChannel` (`studyflow_channel`) on Android 8.0+ (`API 26+`).
* `showTaskAdded` / `showReminder`: Checks `POST_NOTIFICATIONS` permission on Android 13+, attaches a `PendingIntent` (`FLAG_IMMUTABLE`) to reopen `MainActivity` on tap, and posts via `NotificationManagerCompat`.
* `scheduleReminder(Context, String, long)`: Schedules a broadcast to `TaskReminderReceiver` using `AlarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)`.
* `TaskReminderReceiver`: Registered in `AndroidManifest.xml` (`android:exported="false"`). Reads `EXTRA_TASK_NAME` from the broadcast `Intent`, ensures the channel exists, and triggers `NotificationHelper.showReminder`.

### 7. `EdgeGlowView.java` (Custom Edge Glow Overlay)
* Transparent custom `View` placed over the main UI inside a `FrameLayout` (adapted from the `RobniSij` project).
* `onSizeChanged`: Builds an open rounded-rectangle `Path` tracing the left, top, and right screen edges and measures it with `PathMeasure`.
* `TimeAnimator`: Drives frame-by-frame animation across `FADE_IN_MS` (150ms) + `TRAVEL_MS` (2400ms) + `FADE_OUT_MS` (400ms), pausing/resuming with window visibility and respecting `ValueAnimator.areAnimatorsEnabled()` on API 26+.
* `onDraw`: Uses `PathMeasure.getPosTan` to position and rotate `RadialGradient` blooms (`outerBloom`, `innerBloom`) and a 6-step fading trail symmetrically from both bottom corners toward the top center.

---

## Layouts & Drawables

* **`activity_main.xml`**: Uses a root `FrameLayout` so `EdgeGlowView` can draw full-screen over the edges while the inner `LinearLayout` uses `android:fitsSystemWindows="true"` to stay clear of status/navigation bars. `RecyclerView` uses `layout_height="0dp"` + `layout_weight="1"` to fill space between the filter `Spinner` and the bottom button.
* **`activity_add_task.xml`**: Wraps a vertical `LinearLayout` in a `ScrollView` (`fillViewport="true"`, `fitsSystemWindows="true"`) so form controls remain accessible on smaller screens and when the keyboard is open.
* **`activity_task_detail.xml`**: Simple vertical `LinearLayout` displaying task details with `tools:text` preview values.
* **`item_task.xml`**: Vertical `LinearLayout` card (`surface_dark` background) containing title, formatted info line, two `CheckBox` controls, and a `Podrobnosti` `Button`.
* **`glow_button.xml`**: `<layer-list>` drawable combining two translucent outer purple rectangles (`#289B8AFF`, `#529B8AFF`) behind the main gradient pill (`#9B8AFF` -> `#6352D9`) and border (`#D2C8FF`).

---

## Key Java & Android Concepts Used

* **Modern Activity Results & Permissions:** Uses `ActivityResultLauncher` (`StartActivityForResult` and `RequestPermission`) instead of deprecated `startActivityForResult` / `onRequestPermissionsResult`.
* **Type-safe Intent Extras:** Uses `IntentCompat.getSerializableExtra(..., Task.class)` to avoid deprecated `getSerializableExtra(String)` overloads on newer Android APIs.
* **RecyclerView ViewHolder Recycling:** Detaches `CheckBox` listeners (`setOnCheckedChangeListener(null)`) before updating checked state during `onBindViewHolder`, and updates filtered items with `notifyItemRangeRemoved` / `notifyItemRangeInserted`.
* **Background Timed Notifications without Extra Permissions:** Uses `AlarmManager.setAndAllowWhileIdle` + `BroadcastReceiver` + `PendingIntent.FLAG_IMMUTABLE` so reminders fire even if the app is closed, without requiring Android 12+ `SCHEDULE_EXACT_ALARM` permissions.
* **Custom `View` & `Canvas` Graphics:** Combines `Path`, `PathMeasure`, `RadialGradient` shaders, `TimeAnimator`, and `Canvas` transformations (`translate`, `rotate`, `scale`) for hardware-accelerated edge lighting.
* **Resource Externalization:** Keeps UI text, string format templates (`%1$s`), and spinner options (`<string-array>`) in `strings.xml` rather than hardcoding them in Java.
