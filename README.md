# Event Planner - Android Application
### SIT708 - Mobile Application Development

---

## Overview

Event Planner is a personal event management Android application built entirely in Java. The application allows users to create, view, edit, and delete upcoming personal events across five categories: Work, Social, Travel, Health, and Other. All data is stored locally on the device using the Room Persistence Library, meaning the application works completely offline with no internet connection required.

---

## Student Information

- **Student Name:** [Your Name]
- **Student ID:** [Your ID]
- **Unit:** SIT708 - Mobile Application Development
- **Task:** Task 3.1

---

## Features

- Add new events with a title, category, location, date, and time
- View all upcoming events in a scrollable list sorted by date ascending
- Edit any existing event with pre-filled form fields
- Delete events using the delete button on each card or by swiping left or right
- Undo accidental deletions via a Snackbar action
- Empty state message displayed when no events exist
- Date and time selection via native Android picker dialogs
- Input validation preventing empty titles and past dates
- Bottom navigation bar for switching between the event list and add event screens
- Data survives screen rotation through the ViewModel architecture

---

## Tech Stack

| Component | Library / Tool |
|---|---|
| Language | Java (no Kotlin) |
| Minimum SDK | 21 (Android 5.0 Lollipop) |
| Target SDK | 34 (Android 14) |
| Database | Room Persistence Library 2.6.1 |
| Architecture | MVVM (Model-View-ViewModel) |
| Navigation | Jetpack Navigation Component 2.8.5 |
| UI Components | Material Design Components 1.13.0 |
| List Display | RecyclerView 1.3.2 |
| Reactive Data | LiveData 2.6.2 |
| State Survival | ViewModel 2.6.2 |
| Build System | Gradle with Kotlin DSL |

---

## Project Structure

```
com.example.eventplanner/
│
├── MainActivity.java                  Single activity host for all fragments
│
├── model/
│   └── Event.java                     Room entity with id, title, category,
│                                      location, and dateTime fields
│
├── database/
│   ├── EventDao.java                  DAO interface with insert, update,
│   │                                  delete, and query methods
│   └── AppDatabase.java               Singleton RoomDatabase instance
│
├── repository/
│   └── EventRepository.java           Abstracts DAO calls; runs writes on
│                                      a background ExecutorService thread
│
├── viewmodel/
│   └── EventViewModel.java            AndroidViewModel exposing LiveData
│                                      to the UI layer
│
└── ui/
    ├── EventListFragment.java         Dashboard showing all events in a
    │                                  RecyclerView with swipe and button delete
    ├── AddEventFragment.java          Form for creating a new event with
    │                                  date and time picker dialogs
    ├── EditEventFragment.java         Pre-filled form for updating an existing
    │                                  event, navigated to via NavController
    └── EventAdapter.java              RecyclerView adapter with click and
                                       delete listener interfaces

res/
│
├── layout/
│   ├── activity_main.xml              NavHostFragment + BottomNavigationView
│   ├── fragment_event_list.xml        RecyclerView + empty state layout
│   ├── fragment_add_event.xml         Add event form layout
│   ├── fragment_edit_event.xml        Edit event form layout
│   └── item_event.xml                 Individual event card layout
│
├── navigation/
│   └── nav_graph.xml                  Navigation graph with three destinations
│                                      and one action connecting list to edit
│
├── menu/
│   └── bottom_nav_menu.xml            Two-item bottom navigation menu
│
├── drawable/
│   ├── ic_events.xml                  Calendar vector icon for bottom nav
│   ├── ic_add.xml                     Plus vector icon for bottom nav
│   ├── ic_delete.xml                  Trash vector icon for delete button
│   ├── category_badge.xml             Rounded rectangle badge background
│   └── spinner_background.xml         Outlined rectangle for category spinner
│
└── values/
    ├── strings.xml                    App strings and categories string array
    ├── colors.xml                     Color definitions
    └── themes.xml                     Material3 DayNight NoActionBar theme
```

---

## Architecture

The application follows the MVVM (Model-View-ViewModel) architecture pattern as recommended by Google for Android development.

```
UI Layer (Fragments)
        |
        | observes LiveData
        v
ViewModel Layer (EventViewModel)
        |
        | calls
        v
Repository Layer (EventRepository)
        |
        | reads/writes on background thread
        v
Database Layer (Room - AppDatabase, EventDao)
        |
        | persists to
        v
SQLite Database (on-device storage)
```

**UI Layer** - Fragments observe LiveData. They never directly access the database or repository. They only call ViewModel methods and react to LiveData emissions.

**ViewModel Layer** - Holds and exposes LiveData. Survives configuration changes such as screen rotation so the UI does not reload data unnecessarily. Uses AndroidViewModel to hold the Application reference needed by the repository.

**Repository Layer** - Single source of truth for data operations. All insert, update, and delete operations are dispatched to a background thread via a single-threaded ExecutorService because Room prohibits database access on the main thread.

**Database Layer** - Room handles all SQL generation, query validation at compile time, and object mapping. The AppDatabase singleton is created once using double-checked locking to prevent concurrent instantiation.

---

## Data Model

### Event Entity

| Field | Type | Description |
|---|---|---|
| id | int | Primary key, auto-generated by Room |
| title | String | Name of the event, required |
| category | String | One of: Work, Social, Travel, Health, Other |
| location | String | Optional location or venue |
| dateTime | long | Unix timestamp in milliseconds |

The dateTime field is stored as a long (Unix timestamp) rather than a formatted string. This approach is timezone-safe, allows straightforward sorting via an ORDER BY clause, and makes date arithmetic simple without string parsing.

---

## Navigation

Navigation is managed entirely by the Jetpack Navigation Component. MainActivity hosts a single NavHostFragment and a BottomNavigationView.

- EventListFragment is the start destination
- AddEventFragment is the second bottom navigation tab
- EditEventFragment is reached via a navigation action from EventListFragment, passing the selected event's integer ID as a bundle argument

When the user navigates to EditEventFragment, the bottom navigation bar is hidden via an OnDestinationChangedListener registered in MainActivity. It reappears when the user navigates back.

The BottomNavigationView item IDs match the fragment IDs in the navigation graph exactly, which allows NavigationUI.setupWithNavController to handle all tab switching automatically.

---

## Validation Rules

The following validation is enforced in both AddEventFragment and EditEventFragment before saving:

1. Title must not be empty. A Snackbar error is shown if the field is blank.
2. A date must be selected using the date picker. The isDatePicked boolean flag tracks this explicitly rather than relying on the Calendar object's default value.
3. The selected date must not be before today. The comparison is made at the day level by zeroing out the time components of both the selected date and today's date. This means selecting today is valid regardless of the current time of day.
4. If the user selects a date but does not pick a time, the time defaults to 23:59 to ensure the event saves correctly for that day without failing the past-date check.

---

## Delete Behaviour

Events can be deleted in two ways:

**Delete button** - Each event card in the RecyclerView has a red trash icon button in the top-right corner. Tapping it immediately deletes the event and shows a Snackbar with an UNDO action. Because the button is a child view with its own click listener, tapping it does not trigger the card's edit navigation action.

**Swipe to delete** - Swiping any event card to the left or right triggers deletion via an ItemTouchHelper callback. The same UNDO Snackbar is shown. Tapping UNDO re-inserts the event into the database and it reappears in the list via LiveData.

---

## Setup and Installation

### Requirements

- Android Studio Hedgehog or later
- Android SDK 34
- Java 8 or later
- A physical Android device running API 21 or higher, or an Android emulator

### Steps

1. Clone or download this repository and open the project folder in Android Studio.
2. Allow Android Studio to sync the Gradle files. All dependencies will be resolved from the local Gradle cache or downloaded from Maven Central and Google Maven.
3. Connect a physical device with USB debugging enabled, or start an Android Virtual Device from the AVD Manager.
4. Click Run or press Shift+F10 to build and install the application.

### Known Dependency Notes

The project uses a resolutionStrategy in build.gradle.kts to force lifecycle-viewmodel to version 2.6.2. This is required because lifecycle-viewmodel 2.8.x is a Kotlin Multiplatform relay artifact that contains no Android classes in its aar file. The AndroidViewModel class used by EventViewModel is only present in the 2.6.x aar. Navigation Component 2.8.5 would otherwise upgrade lifecycle-viewmodel transitively to 2.8.7, causing a compile-time ClassNotFoundException.

---

## Dependencies

```kotlin
// Room
implementation("androidx.room:room-runtime:2.6.1")
annotationProcessor("androidx.room:room-compiler:2.6.1")

// Lifecycle ViewModel and LiveData (pinned to 2.6.2 - see resolutionStrategy)
implementation("androidx.lifecycle:lifecycle-viewmodel:2.6.2")
implementation("androidx.lifecycle:lifecycle-livedata:2.6.2")
implementation("androidx.lifecycle:lifecycle-runtime:2.6.2")

// Navigation Component
implementation("androidx.navigation:navigation-fragment:2.8.5")
implementation("androidx.navigation:navigation-ui:2.8.5")

// RecyclerView
implementation("androidx.recyclerview:recyclerview:1.3.2")

// Material Design
implementation("com.google.android.material:material:1.13.0")

// AppCompat and ConstraintLayout
implementation("androidx.appcompat:appcompat:1.7.1")
implementation("androidx.constraintlayout:constraintlayout:2.2.1")
```

---

## License

This project was created for academic purposes as part of Deakin University's SIT708 unit. It is not intended for commercial distribution.
