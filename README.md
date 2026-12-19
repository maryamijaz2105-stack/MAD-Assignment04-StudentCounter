# Student Counter – Firebase Cloud Firestore (Assignment 04)

**Course:** Mobile Application Development (CS02310) – Fall 2026, The University of Lahore
**Student:** Maryam Ijaz | **ID:** 70144999 | **Section:** 7X

## Objective
An Android app that saves student records to **Firebase Cloud Firestore** with
sequential document IDs (`Student-01`, `Student-02`, `Student-03`, ...) and
retrieves and displays all saved records. The counter is stored in Firestore, so
the sequence continues correctly after the app is closed and reopened.

## Features
- Input screen (XML) with **Student Name** and **Section** fields and a **Save Student** button
- Validation: nothing is saved if either field is empty, and a clear message is shown
- Sequential IDs in the format `Student-01`, `Student-02`, ... generated automatically
- **Persistent counter** in the Firestore document `counters/students`
- Counter increments **only after a successful write** (single Firestore transaction)
- Success/failure messages; fields are cleared after a successful save
- **View Students** screen (RecyclerView) showing document ID, name and section
- Friendly messages for an empty collection and for read failures (with a Retry button)

## Tools & Technologies
- Android Studio, Java, XML layouts (Material Components)
- Firebase Cloud Firestore (BoM 33.1.2)
- Gradle 8.7 / Android Gradle Plugin 8.5.2, minSdk 24, compileSdk 34
- Git & GitHub

## How the counter works
1. `counters/students` holds one field: `nextNumber` (starts at 1 if the document does not exist yet).
2. When **Save Student** is pressed, a Firestore **transaction** reads `nextNumber`, builds the ID
   with `String.format("Student-%02d", nextNumber)`, writes the student document, and writes
   `nextNumber + 1`.
3. A transaction is all-or-nothing, so if the student write fails the counter does not move.
4. Because the counter is stored in the cloud, it survives app restarts and reinstalls.

### Firestore structure
```
students/
  Student-01 -> { name, section, number, createdAt }
  Student-02 -> { ... }
counters/
  students   -> { nextNumber: 3 }
```

## Setup steps
1. **Clone** the repository and open it in Android Studio (use JDK 17).
2. Create your own Firebase project at <https://console.firebase.google.com>, then
   **Build → Firestore Database → Create database** (start in *test mode* for development).
3. Add an **Android app** in Firebase with the package name `com.maryam.studentcounter`
   and download **`google-services.json`**.
4. Place `google-services.json` in the **`app/`** folder (same level as `app/build.gradle`):
   ```
   MAD-Assignment04-StudentCounter/
   └── app/
       ├── google-services.json   <-- put your own file here
       └── build.gradle
   ```
   This file is listed in `.gitignore` and is **not** included in the repository for security reasons.
5. Click **Sync Project with Gradle Files**, then run the app on an emulator or device with internet access.

> ⚠️ **Security note:** Firestore *test mode* rules are open to everyone and expire after 30 days.
> They are used here for development/learning only and are **not suitable for a production app**.

## Screenshots
| Input screen | Validation error |
|---|---|
| ![Input screen](docs/screenshots/input_screen.png) | ![Validation](docs/screenshots/validation.png) |

| Student list | Firestore console |
|---|---|
| ![Student list](docs/screenshots/student_list.png) | ![Firestore](docs/screenshots/firestore_console.png) |

## Project structure
```
app/src/main/java/com/maryam/studentcounter/
  MainActivity.java         input, validation, transactional save + counter
  StudentListActivity.java  loads and displays records (empty/error states)
  StudentAdapter.java       RecyclerView adapter
  Student.java              model class
app/src/main/res/layout/
  activity_main.xml, activity_student_list.xml, item_student.xml
```
