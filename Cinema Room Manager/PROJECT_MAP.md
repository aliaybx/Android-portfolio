# Cinema Room Manager — PROJECT_MAP

## [TECH_STACK]

| Component | Version | Notes |
|-----------|---------|-------|
| Kotlin (AGP bundled) | 2.2.10 | Built-in via AGP 9.0 |
| AGP | 9.0.1 | Built-in Kotlin support enabled |
| Gradle | 9.1.0 | Minimum for AGP 9.0 |
| Compose BOM | 2026.04.01 | Compose 1.11.0 stable |
| minSdk | 26 | Android 8.0 |
| targetSdk / compileSdk | 36 | Android 17 |
| Hilt / Dagger | 2.59.2 | DI via KSP |
| Room | 2.7.0 | Local database via KSP |
| KSP | 2.2.10-2.0.2 | Matches AGP's bundled Kotlin |
| Navigation Compose | 2.9.0 | |
| Material Icons | core | Back, Add, Delete, Edit, Info, ArrowForward |

## [SYSTEM_FLOW]

```
[RoomListScreen] ──→ [AddEditRoomScreen]
       │
       ▼
[ScreeningListScreen] ──→ [AddEditScreeningScreen]
       │
       ▼
[SeatsScreen] ──→ grid select ──→ customer name dialog ──→ booking saved
```

## [ARCHITECTURE]

```
com.cinemamanager/
├── CinemaApp.kt              (@HiltAndroidApp)
├── MainActivity.kt           (Single Activity, NavHost)
├── data/
│   ├── CinemaDatabase.kt     (Room DB + RoomDao, ScreeningDao, BookingDao)
│   ├── model/ (RoomEntity, ScreeningEntity, BookingEntity)
│   └── repository/ (RoomRepository, ScreeningRepository, BookingRepository)
├── domain/model/ (Room, Screening, SeatStatus, Booking)
├── ui/
│   ├── theme/ (Theme, Color, Type)
│   ├── components/ (SeatMap, AppTopBar)
│   ├── nav/ (NavGraph, Routes)
│   ├── rooms/ (RoomListScreen, AddEditRoomScreen + ViewModels)
│   ├── screenings/ (ScreeningListScreen, AddEditScreeningScreen + ViewModels)
│   └── seating/ (SeatsScreen, BookingViewModel)
└── di/ (DatabaseModule, RepositoryModule)
```

## [ORPHANS & PENDING]

- [x] Gradle wrapper 9.1.0
- [x] Version catalog (libs.versions.toml)
- [x] Room CRUD with delete cascade
- [x] Screening CRUD with room picker
- [x] Seat map with interactive grid
- [x] Booking with customer name dialog
- [x] Error handling (Snackbar, try-catch, empty states)
- [x] Build passes with 0 warnings
- [ ] Compose UI tests (JUnit + Compose Test v2)
- [ ] Baseline Profile generation
- [ ] Dark theme

## [MILESTONES]

| # | Milestone | Status | Verification |
|---|-----------|--------|--------------|
| M1 | Project scaffold | ✅ | `./gradlew assembleDebug` passes |
| M2 | Room CRUD | ✅ | Can add/list/edit/delete rooms |
| M3 | Screening CRUD | ✅ | Can add/list/edit/delete screenings |
| M4 | Seat map + booking | ✅ | Interactive grid with booking dialog |
| M5 | Polish & testing | ✅ | Zero warnings, error handling, edge cases covered |
