# Meeting Room Booking System

A simple Java application designed to manage meeting room reservation. This project is the initial
milestone of a service that will gradually evolve. At this stage, it runs locally and handles operations
using in-memory data structures.

# Prerequisites

- **Java JDK 21** or higher
-  **Apache Maven 3.9+**

# Stack
- **Java 21**
- **Apache Maven**
- **JUnit**

## Assumptions

- **Time zone:** for this exercise, all inputs (start and end times) are assumed to be in the same time zone as the office. The service performs no time zone conversion, which is why `LocalDateTime` is used instead of `ZonedDateTime`.
- **Clock:** `BookingService` receives a `java.time.Clock` through its constructor, which defines the current moment used to reject bookings in the past. Tests use a fixed `Clock` so results do not depend on when they run.
- **Storage:** bookings are stored in memory only, so they are lost when the application stops.

# How to Build and Run Tests
To compile the project and execute all unit tests using JUnit 5, run the
following command in the project root directory:

`mvn test`

Expected output:

`[INFO] BUILD SUCCESS`

# How to Run the Application

## Option 1: Via Terminal

1. Compile the project

`mvn compile`

2. Execute the Main class:

`java -cp target/classes exadel.ai.booking.Main`

## Option 2: Via IDE

- **Open the project in you IDE.**
- **Navigate to src/main/java/exadel/ai/booking/Main.java**
- **Right-click the Main.java file (or click the green play icon) and select Run 'Main.main'**
