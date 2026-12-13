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

## Current Scope and Limitations

- This is an educational, in-memory simulator; it is not connected to IRCTC or any live railway reservation system.
- Train details and routes are predefined in the source code.
- Bookings are not persisted. All booking data is lost when the application exits.
- There is no user authentication, payment gateway, graphical interface, or database integration.
- Fares, capacities, and refund percentages are illustrative application rules.

## Contributing

Suggestions and improvements are welcome. To contribute, fork the repository, create a feature branch, make your changes, and open a pull request.

## License

No license has been specified for this repository yet. Unless a license is added, the project remains under the default copyright terms.
