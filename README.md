# Smart Railway Ticket Booking & Reservation Simulator

A menu-driven, console-based railway reservation simulator written in **Java**. It models train routes, coach-wise seat availability, ticket booking and cancellation, fare calculation, and concurrent booking counters.

The project is designed to demonstrate core object-oriented programming and Java concurrency concepts through a small railway booking domain.

## Features

- **Train and route selection** – choose between predefined trains and select valid boarding and destination stations.
- **Coach-wise availability** – view seats available for AC First Class, AC Second Class, Sleeper, and General coaches.
- **Ticket booking** – book a seat for a passenger and generate a unique PNR.
- **Section-based seat allocation** – seats are tracked between individual route legs, so a seat can be reused on non-overlapping journey sections.
- **Ticket cancellation** – cancel a booking using its PNR and release the reserved seat.
- **Fare calculation** – each ticket type uses its own fare calculation.
- **Refund handling** – premium AC tickets and economy tickets use different cancellation refund policies.
- **Seat map** – view a text-based seat map for a selected train, coach, and journey section.
- **Booking history** – display all active bookings.
- **Concurrent booking simulation** – run multiple booking-counter threads competing for the same seats, with synchronization to prevent overbooking.

## Trains Included

The application currently contains two predefined sample trains:

| Train Number | Train Name | Route |
| --- | --- | --- |
| 12607 | Lalbagh Express | Bengaluru → Katpadi → Arakkonam → Chennai |
| 12627 | Karnataka Express | Bengaluru → Anantapur → Kurnool → Secunderabad |

Routes, station codes, and cumulative distances are currently configured in `railway.Main`.

## Coach Types

| Coach | Fare Rate | Seat Capacity |
| --- | ---: | ---: |
| AC First Class | ₹3.00/km | 6 |
| AC Second Class | ₹2.00/km | 10 |
| Sleeper | ₹1.00/km | 20 |
| General | ₹0.50/km | 30 |

Fare calculations also include class-specific reservation charges and taxes where implemented. These are simulator rules, not official railway fares.

## Tech Stack

- **Language:** Java
- **Core APIs:** Java Collections Framework, `Scanner`, `StringBuilder`
- **Concurrency:** `Thread`, `Runnable`, `synchronized`, `CountDownLatch`, `AtomicInteger`
- **Data structures:** arrays, maps, and concurrent maps

## Project Structure

```text
RailwayBooking/
├── src/
│   └── railway/
│       ├── Main.java
│       ├── booking/
│       │   ├── AC1Tier.java
│       │   ├── AC2Tier.java
│       │   ├── BookingCounter.java
│       │   ├── BookingService.java
│       │   ├── EconomyCancellationHandler.java
│       │   ├── GeneralTicket.java
│       │   ├── PNRGenerator.java
│       │   ├── PremiumCancellationHandler.java
│       │   ├── Refundable.java
│       │   ├── Sleeper.java
│       │   └── Ticket.java
│       ├── exceptions/
│       │   ├── InvalidPNRException.java
│       │   └── SeatUnavailableException.java
│       └── trains/
│           ├── Coach.java
│           ├── CoachType.java
│           ├── SeatMapBuilder.java
│           └── Train.java
└── README.md
```

## Prerequisites

- JDK 8 or later
- A terminal or command prompt

Check that Java is installed:

```bash
java -version
javac -version
```

## Build and Run

Run these commands from the repository root.

### Linux / macOS / Git Bash

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out railway.Main
```

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out railway.Main
```

## Using the Application

After launching, the application displays an interactive menu:

| Option | Action |
| --- | --- |
| 1 | View train routes and seat availability |
| 2 | Book a ticket |
| 3 | Cancel a ticket using its PNR |
| 4 | View a coach seat map for a selected journey section |
| 5 | View all active bookings |
| 6 | Simulate multiple concurrent booking counters |
| 0 | Exit |

Follow the prompts to select a train, boarding station, destination station, coach, and passenger name.

### Concurrent booking simulation

Choose option **6**, select the train and journey section, choose a coach, and enter the number of counters and customer names. The simulator distributes customers across counter threads and starts them together. Successful and failed bookings are counted and displayed.

## Project Flow

The application follows a menu-driven workflow. The user interacts with the console interface in `Main.java`, while `BookingService` coordinates booking and cancellation operations across the train, coach, and ticket classes.

### Overall Application Flow

```mermaid
flowchart TD
    A([Start]) --> B[Initialize sample trains and BookingService]
    B --> C[Display main menu]
    C --> D{User choice}
    D -->|1| E[Display routes and seat availability]
    D -->|2| F[Book a ticket]
    D -->|3| G[Cancel ticket using PNR]
    D -->|4| H[Display seat map]
    D -->|5| I[Display active bookings]
    D -->|6| J[Run concurrent booking simulation]
    D -->|0| K([Exit])
    E --> C
    F --> C
    G --> C
    H --> C
    I --> C
    J --> C
```

### Ticket Booking Flow

1. The user selects a train, boarding station, destination station, and coach type.
2. The application validates the station selection and passenger name.
3. `BookingService` validates the station codes and confirms that the destination comes after the boarding station on the selected route.
4. The selected `Coach` searches for a seat that is free across every leg of the requested journey section.
5. The seat allocation method is synchronized, preventing concurrent threads from booking the same seat on overlapping journey legs.
6. A unique PNR is generated, and the appropriate ticket subtype is created based on the selected coach.
7. The ticket and its associated train are stored in the active booking maps.
8. The booking confirmation, including the PNR, seat number, route, and calculated fare, is displayed.

```mermaid
flowchart TD
    A([User selects Book Ticket]) --> B[Select train and journey section]
    B --> C[Select coach and enter passenger name]
    C --> D[BookingService validates route and station codes]
    D --> E{Valid request?}
    E -->|No| F[Display validation error]
    E -->|Yes| G[Coach searches for a free seat]
    G --> H{Seat available?}
    H -->|No| I[Raise SeatUnavailableException]
    H -->|Yes| J[Reserve seat for selected route legs]
    J --> K[Generate unique PNR]
    K --> L[Create coach-specific Ticket object]
    L --> M[Store ticket and train reference]
    M --> N[Display booking confirmation]
    F --> O([Return to menu])
    I --> O
    N --> O
```

### Ticket Cancellation Flow

1. The user enters the PNR of the ticket to cancel.
2. `BookingService` validates the PNR format and looks up the active booking.
3. If no matching booking exists, an `InvalidPNRException` is raised.
4. For a valid booking, the associated seat is released for the ticket's journey section.
5. The application selects the appropriate refund handler: premium cancellation for AC tickets or economy cancellation for Sleeper and General tickets.
6. The refund is calculated and displayed, and the booking is removed from the active booking records.

### Concurrent Booking Flow

When the user selects the concurrent simulation:

1. Customer names are collected and distributed across the requested number of booking counters.
2. A separate `BookingCounter` thread is created for each counter.
3. All threads wait on a shared `CountDownLatch`.
4. The latch is released so the counters begin processing their queues.
5. Each counter calls the same `BookingService` to book seats.
6. Synchronized seat allocation ensures that overlapping journeys cannot reserve the same seat simultaneously.
7. `AtomicInteger` counters track successful and failed bookings, and the final totals are displayed.

## Object-Oriented and Java Concepts Demonstrated

- **Abstraction and inheritance:** `Ticket` is an abstract base class extended by the four ticket classes.
- **Polymorphism:** each ticket subtype implements `calculateFare()` differently.
- **Interfaces:** `Refundable` defines the refund calculation contract.
- **Enums:** `CoachType` stores coach display names, rates, and capacities.
- **Encapsulation:** train, coach, and ticket state is managed through class methods.
- **Custom exceptions:** `InvalidPNRException` and `SeatUnavailableException` represent booking errors.
- **Collections:** maps store active bookings and PNR-to-train associations.
- **Multithreading:** `BookingCounter` represents an independent booking counter.
- **Thread safety:** synchronized seat operations prevent two threads from reserving the same seat section; atomic counters track simulation outcomes.
