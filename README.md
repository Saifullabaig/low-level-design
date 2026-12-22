# Low-Level Design in Java

<picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg"><img src=".github/assets/banner-light.svg" width="100%" alt="State diagram of the vending machine module. selectProduct moves it from Idle to Ready, insertCoin to Dispense, dispenseProduct to ReturnChange, and returnChange back to Idle."></picture>

Twelve classic LLD interview systems (ATM, parking lot, vending machine and friends), each one a small Maven module in plain Java with a runnable demo.

Java 17 · Maven multi-module · no dependencies · interview prep · MIT license

I built these in 2024 while preparing for backend interviews, where "design a parking lot" type questions come up a lot. Each module is the answer I'd sketch on a whiteboard, turned into code that compiles and runs: the classes, the pattern that holds them together, and some thought about what happens when two threads hit it at once.

They're interview-sized on purpose, so they aren't production systems. I've gone back through every class and added Javadoc, and wherever a design has a known gap (no balance check in the ATM, car-only parking spots, that kind of thing) there's a `NOTE:` comment saying so. Run `grep -rn "NOTE:" --include='*.java' .` to see the full list.

## The systems

| System | Patterns | The interesting bit |
| --- | --- | --- |
| [ATM](atm) | Command | Withdrawals and deposits are `Transaction` objects with an `execute()` method, and `CashDispenser` is `synchronized` so two withdrawals can't both take the last of the cash. |
| [Car Rental System](carrentalsystem) | Singleton, Strategy | `makeReservation` rejects a booking whose dates overlap an existing one, and payment is a swappable `PaymentProcessor` (credit card or PayPal). |
| [Coffee Vending Machine](coffeevendingmachine) | Singleton (eager) | Each drink is a recipe of `Ingredient` to quantity, and dispensing raises a low-inventory alert when stock drops below a threshold. |
| [Hotel Management](hotelmanagement) | Singleton, Strategy | Rooms move `AVAILABLE → BOOKED → OCCUPIED → AVAILABLE`, and `Room` itself throws `IllegalStateException` on an invalid transition. |
| [In-Memory Database](inmemorydatabase) | Composition | A manager, database, table, row hierarchy with CRUD and created/updated timestamps on each row. Domain model only for now. |
| [Logging Framework](loggingframework) | Singleton, Strategy | Swapping `LoggerConfig` at runtime changes both the level filter and the destination (console, file or a simulated database). |
| [Movie Ticket Booking](movieticketbookingsystem) | Singleton | `bookTickets` checks every requested seat before marking any of them, so a booking is all or nothing. Domain model only for now. |
| [Parking Lot](parkinglot) | Singleton | Locking happens per level and per spot instead of on the whole lot, so a park or unpark only holds one floor at a time. |
| [Rating Service](ratingservice) | Plain domain model | Survey answers carry weights, which roll up into a per-user rating, an overall average and a per-question average. |
| [Task Management System](taskmanagementsystem) | Singleton | Each user's tasks sit in a `CopyOnWriteArrayList`, which suits a workload that reads (search, filter, history) far more than it writes. |
| [Traffic Signal System](trafficsignalsystem) | Singleton, Observer (stub) | Every road cycles its light on its own thread, and the controller can force a road to green for an emergency vehicle. |
| [Vending Machine](vendingmachine) | State, Singleton | The textbook State pattern: four state classes decide what each button does, so the machine itself has no `if (state == ...)` chains. |

There's also [`maxheap`](maxheap), an array-backed max-heap with insert and delete-at-index. It isn't a system design, I just kept it as a reference implementation.

## Two designs up close

### Vending machine (State pattern)

`VendingMachine` holds one instance of each state and forwards every call (`selectProduct`, `insertCoin`, `dispenseProduct`, ...) to whichever state is current. Each state either does the work and moves the machine on, or prints why the action isn't allowed yet.

```mermaid
classDiagram
    class VendingMachineState {
        <<interface>>
        +selectProduct(Product)
        +insertCoin(Coin)
        +insertNote(Note)
        +dispenseProduct()
        +returnChange()
    }
    class VendingMachine {
        -VendingMachineState currentState
        -Product selectedProduct
        -double totalPayment
        +getInstance() VendingMachine
    }
    VendingMachineState <|.. IdleState
    VendingMachineState <|.. ReadyState
    VendingMachineState <|.. DispenseState
    VendingMachineState <|.. ReturnChangeState
    VendingMachine o-- VendingMachineState : current state
    VendingMachine *-- Inventory
    Inventory o-- Product
```

The happy path through the states looks like this:

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Ready : product selected and in stock
    Ready --> Dispense : enough money inserted
    Ready --> Idle : returnChange (cancel)
    Dispense --> ReturnChange : product dispensed
    ReturnChange --> Idle : change returned
```

### Parking lot

A singleton `ParkingLot` owns a list of `Level`s, and each level owns its `ParkingSpot`s. Parking walks the levels until one finds a free spot that matches the vehicle type. `Level.parkVehicle` and the spot methods are `synchronized`, so the lock is held only for the floor being searched.

```mermaid
classDiagram
    class ParkingLot {
        -List~Level~ levels
        +getInstance() ParkingLot
        +addLevel(Level)
        +parkVehicle(Vehicle) boolean
        +unparkVehicle(Vehicle) boolean
    }
    class Level {
        -int floor
        -List~ParkingSpot~ parkingSpots
        +parkVehicle(Vehicle) boolean
        +unparkVehicle(Vehicle) boolean
    }
    class ParkingSpot {
        -int spotNumber
        -VehicleType vehicleType
        -Vehicle parkedVehicle
        +isAvailable() boolean
    }
    class Vehicle {
        <<abstract>>
        #String licensePlate
        #VehicleType type
    }
    class VehicleType {
        <<enumeration>>
        CAR
        MOTORCYCLE
        TRUCK
    }
    ParkingLot "1" *-- "many" Level
    Level "1" *-- "many" ParkingSpot
    ParkingSpot --> Vehicle : parked
    Vehicle <|-- Car
    Vehicle <|-- MotorCycle
    Vehicle <|-- Truck
    Vehicle --> VehicleType
```

One honest caveat: every `ParkingSpot` is created as a car spot, so the demo truck gets turned away. Supporting mixed spot types is the obvious next step.

## Running a demo

You need JDK 17+ and Maven 3.6+.

1. Compile every module (classes land in `<module>/target/classes`):

   ```bash
   mvn -q compile
   ```

2. Run a module's `Main`. All of them sit in the default package except the logging framework:

   ```bash
   java -cp vendingmachine/target/classes Main
   java -cp parkinglot/target/classes Main
   java -cp loggingframework/target/classes loggingframework.Main
   ```

   Swap in any module name from the table. To build just one, use `mvn -q compile -pl <module>`.

A few demos behave differently:

- `trafficsignalsystem` starts signal threads that never stop, so end it with Ctrl+C.
- `loggingframework` switches to a `FileAppender` halfway through and writes `app.log` in the working directory (git ignores it).
- `inmemorydatabase` and `movieticketbookingsystem` only print a greeting. Their domain models are there, but `Main` doesn't drive them yet.

## Project structure

```text
.
├── pom.xml            # parent POM: Java 17, lists all 13 modules
├── atm/
│   ├── pom.xml        # inherits from the parent
│   └── src/           # sources, default package unless noted
├── parkinglot/
│   └── src/
│       └── vehicletype/   # Vehicle, Car, MotorCycle, Truck, VehicleType
├── ...                # one folder per system, same shape
└── maxheap/
```

The modules keep the flat `src/` layout I first wrote them in. Rather than move every file, the parent POM points `sourceDirectory` at `src` instead of Maven's default `src/main/java`.

## Things I'd improve

- Add JUnit tests per module. Right now each demo is the only check, and the `NOTE:` comments mark the edge cases a test suite should pin down first.
- Give the parking lot real spot types (compact, large, motorcycle) and a fee calculator.
- Wire up `Main` for the in-memory database and movie booking modules.
- Replace the stubbed `notifyObservers()` in the traffic signal system with a real Observer.

## License

[MIT](LICENSE)
