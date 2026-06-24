# Cinema Room Manager

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blueviolet?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-green)
![Android](https://img.shields.io/badge/Android-API%2026%2B-brightgreen?logo=android)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-red)
![Database](https://img.shields.io/badge/Database-Room-orange)
![DI](https://img.shields.io/badge/DI-Hilt-blue)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

A full-featured Android application for managing a cinema's rooms, screenings, seat maps, and customer bookings. Built with **Jetpack Compose**, **MVVM architecture**, **Room database**, and **Hilt dependency injection**.

---

## Overview

Cinema Room Manager allows cinema staff to manage the complete workflow of a movie theater:

1. **Create and manage rooms** — Add screening rooms with row and column configurations
2. **Schedule screenings** — Assign movies to rooms with date/time
3. **Interactive seat booking** — Tap to select seats, enter customer name, confirm booking
4. **Visual seat map** — See booked, available, and selected seats in real-time

The app follows **Clean Architecture** principles with a clear separation between data, domain, and UI layers.

---

## Features

- **Room Management** — Create, edit, and delete screening rooms with configurable dimensions
- **Screening Management** — Schedule movies with room picker and datetime selection
- **Interactive Seat Grid** — Tap to select/deselect seats; color-coded status (available, booked, selected)
- **Customer Booking** — Enter customer name via dialog when confirming booking
- **Persistent Storage** — All data saved to local Room database with proper cascade deletes
- **Real-time State** — Seats update immediately after booking
- **Navigation** — Clean screen flow with Jetpack Navigation Compose
- **Error Handling** — Snackbar notifications for errors, empty state screens

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin** | Primary language |
| **Jetpack Compose** | Declarative UI framework |
| **Material 3** | Material Design components |
| **MVVM Architecture** | ViewModel + StateFlow pattern |
| **Room Database** | Local persistence with DAO pattern |
| **Hilt (Dagger)** | Dependency injection |
| **KSP** | Kotlin Symbol Processing for Room |
| **Navigation Compose** | Screen-to-screen navigation |
| **Coroutines & Flow** | Async data operations |

---

## Architecture

```
com.cinemamanager/
├── CinemaApp.kt                 # @HiltAndroidApp
├── MainActivity.kt              # Single Activity, setContent
├── data/
│   ├── CinemaDatabase.kt        # Room DB + DAOs
│   ├── model/                   # Room entities (RoomEntity, ScreeningEntity, BookingEntity)
│   └── repository/              # RoomRepository, ScreeningRepository, BookingRepository
├── domain/model/                # Domain models (Room, Screening, SeatStatus, Booking)
├── ui/
│   ├── theme/                   # Compose theme, colors, typography
│   ├── components/              # Reusable components (SeatMap, AppTopBar)
│   ├── nav/                     # NavGraph, Routes
│   ├── rooms/                   # RoomListScreen, AddEditRoomScreen, ViewModels
│   ├── screenings/              # ScreeningListScreen, AddEditScreeningScreen, ViewModels
│   └── seating/                 # SeatsScreen, BookingViewModel
└── di/                          # DatabaseModule, RepositoryModule
```

**Data Flow:** `UI (Compose)` → `ViewModel` → `Repository` → `Room DAO` → `SQLite`

---

## Screenshots

<!-- Add screenshots to the screenshots/ folder and reference them here -->
```
screenshots/
├── room_list.png
├── add_room.png
├── screening_list.png
├── seat_map.png
└── booking_dialog.png
```

---

## What I Learned

- **MVVM + Clean Architecture** — Separating data, domain, and presentation layers for testability
- **Room Database** — Entities, DAOs, type converters, and relationship management with cascade deletes
- **Hilt DI** — Module definitions, provided dependencies, and @HiltViewModel integration
- **Jetpack Compose** — State hoisting, `remember`/`mutableStateOf`, recomposition management
- **Navigation Compose** — Type-safe routes, back stack management, argument passing
- **State Management** — Using `StateFlow` for reactive UI updates from database changes
- **Seat Map UI** — Custom grid composable with dynamic color coding, selection, and booking logic

---

## Installation

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17+
- Android SDK 36+

### Steps

```bash
# Clone the repository
git clone https://github.com/aliaybx/cinema-room-manager.git

# Open in Android Studio and sync Gradle

# Run on emulator or device
./gradlew installDebug
```

Or build the APK directly:
```bash
./gradlew assembleDebug
```

APK location: `app/build/outputs/apk/debug/app-debug.apk`

---

## Future Improvements

- [ ] **Dark Mode** — Complete dark theme implementation
- [ ] **Search & Filter** — Filter screenings by movie name or date
- [ ] **Customer History** — View all bookings for a specific customer
- [ ] **Multiple Cinema Support** — Switch between different cinema locations
- [ ] **Cloud Sync** — Sync data across devices using Firebase
- [ ] **Notifications** — Remind customers of upcoming screenings
- [ ] **Analytics Dashboard** — View booking statistics and trends
- [ ] **Compose UI Tests** — Automated UI testing with Compose Test

---

## License

This project is available under the MIT License. See [LICENSE](LICENSE) for details.

---

## Author

**Ali Aybx** — Junior Android/Kotlin Developer  
[GitHub](https://github.com/aliaybx) • [LinkedIn](https://www.linkedin.com/in/ali-ayoub-233632369/)