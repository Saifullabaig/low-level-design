# Low-Level Design in Java

<picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg"><img src=".github/assets/banner-light.svg" width="100%" alt="State diagram of the vending machine module. selectProduct moves it from Idle to Ready, insertCoin to Dispense, dispenseProduct to ReturnChange, and returnChange back to Idle."></picture>

Twelve classic LLD interview systems (ATM, parking lot, vending machine and friends), each one a small Maven module in plain Java with a runnable demo.

Java 17 · Maven multi-module · no runtime dependencies · interview prep · MIT license

I built these in 2024 while preparing for backend interviews, where "design a parking lot" type questions come up a lot. Each module is the answer I'd sketch on a whiteboard, turned into code that compiles and runs: the classes, the pattern that holds them together, and some thought about what happens when two threads hit it at once.

They're interview-sized on purpose, so they aren't production systems. I've gone back through every class and added Javadoc, and wherever a design has a known gap (the ATM's PIN check is a stub, hotel rooms hold one booking at a time, that kind of thing) there's a `NOTE:` comment saying so. Run `grep -rn "NOTE:" --include='*.java' .` to see the full list.

## The systems

| System | Patterns | The interesting bit |
| --- | --- | --- |
| [ATM](atm) | Command | Withdrawals and deposits are `Transaction` objects with an `execute()` method, and a withdrawal checks the cash, debits the account and dispenses under one lock, so nobody is debited for cash the machine didn't have. |
| [Car Rental System](carrentalsystem) | Singleton, Strategy | Search and booking both compare the requested dates with the car's actual reservations, so a car booked next week still shows up for today. Payment is a swappable `PaymentProcessor` (credit card or PayPal). |
| [Coffee Vending Machine](coffeevendingmachine) | Singleton (eager) | Each drink is a recipe of `Ingredient` to quantity, and dispensing raises a low-inventory alert when stock drops below a threshold. |
| [Hotel Management](hotelmanagement) | Singleton, Strategy | Rooms move `AVAILABLE → BOOKED → OCCUPIED → AVAILABLE`, or back to `AVAILABLE` if the booking is cancelled before check-in. `Room` itself throws `IllegalStateException` on an invalid transition. |
| [In-Memory Database](inmemorydatabase) | Composition | A manager, database, table, row hierarchy with CRUD and created/updated timestamps on each row. Reading or updating a missing row throws an exception that names the key. |
| [Logging Framework](loggingframework) | Singleton, Strategy | Swapping `LoggerConfig` at runtime changes both the level filter and the destination (console, file or a simulated database). |
| [Movie Ticket Booking](movieticketbookingsystem) | Singleton | `bookTickets` checks every requested seat before marking any of them, so a booking is all or nothing, and two users can't both get the same seat. |
| [Parking Lot](parkinglot) | Singleton | Locking happens per level and per spot instead of on the whole lot, so a park or unpark only holds one floor at a time. Spots have a type, and a vehicle only takes a spot of its own type. |
| [Rating Service](ratingservice) | Plain domain model | Survey answers carry weights, which roll up into a per-user rating, an overall average and a per-question average. |
| [Task Management System](taskmanagementsystem) | Singleton | Each user's tasks sit in a `CopyOnWriteArrayList`, which suits a workload that reads (search, filter, history) far more than it writes. |
| [Traffic Signal System](trafficsignalsystem) | Singleton, Observer (stub) | Every road cycles its light on its own thread, and an emergency cuts into the current phase, holds green for a set time and then restarts that road's cycle at red. |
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
    Ready --> Idle : returnChange (cancel and refund)
    Dispense --> ReturnChange : product dispensed
    ReturnChange --> Idle : change returned, payment cleared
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

A level is created with a number of spots per vehicle type, for example `new Level(2, Map.of(VehicleType.CAR, 2, VehicleType.TRUCK, 1))`. Matching is strict: a motorcycle won't take a free car spot. In the demo a second truck is turned away while the only truck spot is taken, and gets in once the first one leaves.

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

Two demos behave a little differently:

- `trafficsignalsystem` runs its signal threads for about four seconds and then stops them.
- `loggingframework` switches to a `FileAppender` halfway through and writes `app.log` in the working directory (git ignores it).

## Testing

Every module has JUnit 5 tests in `<module>/test`. Run them all, or just one module:

```bash
mvn verify
mvn verify -pl atm
```

They cover the core behaviour of each design and the edge cases I got wrong the first time, like exact payment in the vending machine or cancelling a hotel booking before check-in. The ATM, parking lot and movie booking modules also have a race test: two threads go for the last cash, spot or seat over and over, and exactly one may win each time.

JUnit is the only dependency and it's test scope. GitHub Actions runs `mvn -B verify` on Java 17 for every push and pull request.

## Project structure

```text
.
├── pom.xml            # parent POM: Java 17, lists all 13 modules
├── atm/
│   ├── pom.xml        # inherits from the parent
│   ├── src/           # sources, default package unless noted
│   └── test/          # JUnit 5 tests
├── parkinglot/
│   ├── src/
│   │   └── vehicletype/   # Vehicle, Car, MotorCycle, Truck, VehicleType
│   └── test/
├── ...                # one folder per system, same shape
└── maxheap/
```

The modules keep the flat layout I first wrote them in. Rather than move every file, the parent POM points `sourceDirectory` at `src` and `testSourceDirectory` at `test` instead of Maven's default `src/main/java` and `src/test/java`.

## Things I'd improve

- Check the PIN in the ATM. `authenticateUser` is still a stub that accepts every card.
- Make hotel bookings date-aware. A room holds one reservation at a time, whatever the dates.
- Add a fee calculator to the parking lot, and let small vehicles use bigger spots when theirs are full.
- Coordinate the traffic lights. Each road cycles on its own, so two crossing roads can both be green.
- Replace the stubbed `notifyObservers()` in the traffic signal system with a real Observer.

## License

[MIT](LICENSE)
