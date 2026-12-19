# JEI Smart Campus Study Room Booking App

Android app for JEI University students to browse study rooms, see booked time slots, and reserve a room without a double booking. Administrators can close a room for maintenance.

Student: RAI SPANDAN (2025621055)

This project follows the midterm planning proposal: Kotlin, View Binding, Material 3, Navigation with Safe Args, RecyclerView + ListAdapter, and a local Room (SQLite) database named `campus_booking_database`.

## What you can do

- Sign in as a student or an administrator.
- Browse rooms, search by name or building, and filter by capacity.
- Open a room, move between dates, and see confirmed bookings.
- Book a slot. The app blocks past dates, end times that are not after the start, bookings longer than 3 hours, closed rooms, and overlapping confirmed bookings.
- View, cancel, or check out your own bookings.
- As an administrator, open or close a room. A closed room cannot be booked.

## Demo accounts

Sample accounts are created on the phone the first time the database is built. They stay on the device. This README does not list passwords.

On the sign-in screen, tap **Student · RAI SPANDAN** or **Admin · Park Hana**, then tap Sign in.

Kim Minjun already has a booking today from 10:00 to 12:00 in Study Room A-202, so that slot is a ready conflict example. Quiet Room C-001 starts closed.

## Run it

1. Install Android Studio with Android SDK 36.
2. Open this repository folder in Android Studio.
3. Let Gradle sync. If `local.properties` points at the wrong SDK, delete that file and let Android Studio recreate it.
4. Run the `app` configuration on an emulator or a phone (Android 8.0 / API 26 or newer).

From a terminal, with the SDK installed:

```bash
gradlew.bat :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project map

```
app/src/main/java/com/jei/campusbooking/
  data/            Room entities, DAOs, database seed, repositories
  domain/          Booking rules (date, time, 3-hour limit)
  ui/login         Sign in
  ui/roomlist      Room list, search, capacity filter
  ui/roomdetail    Room facts, date, booked slots, admin switch
  ui/booking       Booking form and conflict check
  ui/mybookings    History, cancel, check-out
```

Screen flow: Sign in → Room list → Room detail → Book a room → My Bookings. The bottom bar switches between Rooms and My Bookings.

## Stack

- Kotlin, minSdk 26, compileSdk 36
- Android Gradle Plugin 8.7.3, Gradle 8.11.1
- Jetpack Navigation 2.8.5 and Safe Args
- Room 2.6.1 with KSP
- Material Components 1.12
- Coroutines and Flow

No network permission and no API keys. All rooms and bookings stay in the local database.

## Final submission files

The `submission` folder holds the final assignment documents:

- `01_Midterm_Project_Proposal.pdf`
- `03_Project_Demo_Video.mp4` (3 minutes 25 seconds)
- `04_Actual_Development_Prompts.pdf`
- `05_Final_Development_Report.pdf`

The midterm planning notes are still in `proposal.md` and `schema_notes.txt`.
