# Design Notes — Cinema Room Manager

## App Flow
```
Room List → Add/Edit Room
    ↓
Screening List → Add/Edit Screening
    ↓
Seat Map → Customer Name → Booking Confirmed
```

## Architecture Decisions
- **MVVM + Repository Pattern**: Clean separation of concerns
- **Room Database**: Local-first persistence with reactive Flow queries
- **Hilt DI**: Type-safe dependency injection scoped to Application lifecycle
- **Single Activity**: Navigation Compose manages all screen transitions

## Key Components
- `SeatMap` composable: Dynamic grid rendering with color-coded states
- `BookingRepository`: Coordinates Room + Screening + Booking entities
- `RoomDao`: Query room with screenings for the list screen

## Data Relationships
- Room → (1:N) Screening → (1:N) Booking
- Cascade deletes: Deleting a room removes all its screenings and bookings