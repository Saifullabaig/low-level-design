# Low-Level Design in Java

Object-oriented designs for common low-level design (LLD) interview problems, written in plain Java with no external dependencies. Each system is a self-contained Maven module with a runnable demo.

## Systems

| System | Key classes | Design patterns used | Concurrency notes |
|---|---|---|---|
| [ATM](atm) | `ATM`, `BankingService`, `Account`, `Transaction`, `CashDispenser` | Command (`Transaction.execute()` with `WithdrawalTransaction` / `DepositTransaction`) | `ConcurrentHashMap` of accounts, `synchronized` cash dispensing, `AtomicLong` transaction IDs |
| [Car Rental System](carrentalsystem) | `RentalSystem`, `Car`, `Reservation`, `Customer`, `PaymentProcessor` | Singleton, Strategy (`PaymentProcessor`: credit card / PayPal) | `ConcurrentHashMap` stores; `synchronized` make/cancel reservation |
| [Coffee Vending Machine](coffeevendingmachine) | `CoffeeMachine`, `Coffee`, `Ingredient`, `Payment` | Singleton (eager) | `synchronized` select/dispense; `synchronized` ingredient updates |
| [Hotel Management](hotelmanagement) | `HotelManagementSystem`, `Room`, `Reservation`, `Guest`, `Payment` | Singleton, Strategy (`Payment`: card / cash), enum-driven room lifecycle | `synchronized` book / check-in / check-out; `Room` guards its own state transitions |
| [In-Memory Database](inmemorydatabase) | `DatabaseManager`, `Database`, `Table`, `Row` | Composition hierarchy (manager → database → table → row) | Not thread-safe (plain `HashMap`) |
| [Logging Framework](loggingframework) | `Logger`, `LoggerConfig`, `LogLevel`, `LogMessage`, `LogAppender` | Singleton (eager), Strategy (`LogAppender`: console / file / database) | Eager singleton initialisation is thread-safe; appenders are not synchronized |
| [Movie Ticket Booking](movieticketbookingsystem) | `MovieTicketBookingSystem`, `Show`, `Seat`, `Booking`, `Theater` | Singleton | `synchronized` book / confirm / cancel prevents double-booking; `ConcurrentHashMap` stores; `AtomicLong` booking IDs |
| [Parking Lot](parkinglot) | `ParkingLot`, `Level`, `ParkingSpot`, `Vehicle` (+ `Car`, `MotorCycle`, `Truck`) | Singleton, inheritance-based vehicle hierarchy | `synchronized` park/unpark at level and spot granularity |
| [Rating Service](ratingservice) | `RatingService`, `Survey`, `Question`, `Answer`, `SurveyResponse` | Plain domain model (weighted answers → ratings) | `ConcurrentHashMap` for assignments and responses |
| [Task Management System](taskmanagementsystem) | `TaskManager`, `Task`, `User`, `TaskStatus` | Singleton | `ConcurrentHashMap` + `CopyOnWriteArrayList` per user; per-task `synchronized` updates |
| [Traffic Signal System](trafficsignalsystem) | `TrafficController`, `TrafficLight`, `Road`, `Signal` | Singleton; Observer hook stubbed (`notifyObservers()` placeholder) | One thread per road cycles RED → YELLOW → GREEN; `synchronized` signal change |
| [Vending Machine](vendingmachine) | `VendingMachine`, `VendingMachineState`, `Inventory`, `Product`, `Coin`, `Note` | State (`IdleState`, `ReadyState`, `DispenseState`, `ReturnChangeState`), Singleton | `ConcurrentHashMap` inventory; machine state itself is not synchronized |

Supporting data structure: [`maxheap`](maxheap) is an array-backed max-heap (insert, delete-at-index, sift up/down). It is not a system design but is kept as a reference implementation.

## Build and run

Requires JDK 17+ and Maven 3.6+.

```bash
mvn -q compile                       # compiles every module into <module>/target/classes
```

Run a demo by putting that module's classes on the classpath. All demos use a `Main` class in the default package, except the logging framework, which is packaged:

```bash
java -cp vendingmachine/target/classes Main
java -cp parkinglot/target/classes Main
java -cp loggingframework/target/classes loggingframework.Main
```

Build a single module with `mvn -q compile -pl <module>`.

Notes on specific demos:

- `trafficsignalsystem` starts non-terminating signal threads; stop it with Ctrl+C.
- `loggingframework` switches to a `FileAppender` partway through and writes `app.log` in the working directory (ignored by git).
- `inmemorydatabase` and `movieticketbookingsystem` currently contain the domain model only; their `Main` does not exercise it yet.

## Repository layout

```
.
├── pom.xml                  # parent POM (Java 17, lists all modules)
├── <module>/
│   ├── pom.xml              # inherits from parent; sources read from src/
│   └── src/                 # Java sources (default package unless noted)
├── LICENSE
└── README.md
```

Modules keep the flat `src/` layout they were written in; the parent POM sets `sourceDirectory` to `src` instead of the Maven default `src/main/java`.

## Module notes

**ATM** - `ATM` coordinates a `BankingService` and a `CashDispenser`. Withdrawals and deposits are modelled as `Transaction` subclasses that the banking service executes. Card/PIN authentication is a stub, and balances are not checked before debit.

**Car Rental System** - `RentalSystem` holds cars and reservations, searches by make/model, detects overlapping date ranges before reserving, and charges through a pluggable `PaymentProcessor`. Search currently filters on an availability flag rather than the requested dates.

**Coffee Vending Machine** - The menu (espresso, cappuccino, latte) is defined as recipes mapping `Ingredient` to quantity. Dispensing validates payment and stock, deducts ingredients, returns change and raises a low-inventory alert below a threshold.

**Hotel Management** - Rooms move through `AVAILABLE → BOOKED → OCCUPIED → AVAILABLE`, with invalid transitions rejected by `IllegalStateException`. Check-out computes nights times rate and charges via a `Payment` strategy.

**In-Memory Database** - `DatabaseManager` creates and drops databases; each `Database` manages named `Table`s, and each table stores `Row`s keyed by a primary key with insert, read, update and delete plus created/updated timestamps.

**Logging Framework** - A singleton `Logger` filters messages by `LogLevel` (DEBUG to FATAL) and hands them to the configured `LogAppender`. Changing `LoggerConfig` at runtime swaps both level and destination.

**Movie Ticket Booking** - Shows own a seat map; booking checks every requested seat is available, marks them booked and creates a `PENDING` booking that can be confirmed or cancelled (cancellation releases the seats). Each `Seat` carries its own `SeatType` and price, and the booking total is the sum of seat prices.

**Parking Lot** - A multi-level lot; each `Level` scans its `ParkingSpot`s for a free spot matching the vehicle type. All spots are currently created as car spots, so the demo truck is turned away.

**Rating Service** - Users are assigned a `Survey` of weighted multiple-choice `Question`s. Responses produce a per-user rating, an overall average and a per-question average. Answers are simulated in code rather than read from input.

**Task Management System** - Create, update, delete, keyword-search and filter tasks (by status, due-date range and priority), mark them complete, and view a user's task history. Reassigning a task moves it between users' lists.

**Traffic Signal System** - Each `Road` owns a `TrafficLight` with configurable red/yellow/green durations; the controller cycles every light on its own thread and can force a road to green for emergencies.

**Vending Machine** - A textbook State pattern: each state class decides how to react to `selectProduct`, `insertCoin`/`insertNote`, `dispenseProduct` and `returnChange`, and transitions the machine to the next state.

**Max Heap** - Fixed-capacity array heap with parent/child index arithmetic, `fixHeapAbove` on insert and either sift-up or sift-down when deleting an arbitrary index.

## License

[MIT](LICENSE)
