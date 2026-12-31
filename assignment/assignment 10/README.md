# HorizonHR — Assignment 10: SRP, Strategy Pattern, DI & Design Patterns

## Objective

Demonstrate practical object-oriented design in the **HorizonHR** leave-request domain by:

1. Identifying and refactoring a **Single Responsibility Principle (SRP)** violation combining validation, database access, and email sending.
2. Implementing the **Strategy** pattern with two interchangeable leave-day calculation algorithms (`CalendarDayCalculationStrategy` and `BusinessDayCalculationStrategy`).
3. Using **constructor injection** in `LeaveApplicationService` so it depends on abstractions rather than concrete implementations.
4. Documenting one real HorizonHR use case each for **Factory**, **Adapter**, **Repository**, and **Builder** patterns.
5. Explaining why adding design patterns without a real design need makes code harder to maintain.

See [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md) for the full analysis.

## Project Structure

```text
assignment 10/
├── pom.xml
├── README.md
├── DESIGN_PATTERNS.md
└── src/
    ├── main/java/com/horizonhr/
    │   ├── before/MonolithicLeaveProcessor.java          # Before (SRP violation)
    │   ├── model/
    │   │   ├── LeaveRequest.java
    │   │   └── LeaveSubmissionResult.java
    │   ├── validator/LeaveRequestValidator.java          # Validation only
    │   ├── repository/
    │   │   ├── LeaveRequestRepository.java               # Abstraction
    │   │   └── InMemoryLeaveRequestRepository.java       # Persistence only
    │   ├── notification/
    │   │   ├── NotificationSender.java                   # Abstraction
    │   │   └── EmailNotificationSender.java              # Notification only
    │   ├── strategy/
    │   │   ├── LeaveDayCalculationStrategy.java          # Strategy interface
    │   │   ├── CalendarDayCalculationStrategy.java       # Algorithm 1
    │   │   └── BusinessDayCalculationStrategy.java       # Algorithm 2
    │   └── service/LeaveApplicationService.java          # Constructor-injected coordinator
    └── test/java/com/horizonhr/
        └── LeaveApplicationServiceTest.java
```

## Running the Tests

```powershell
mvn test
```

## Tests Covered

- `CalendarDayCalculationStrategy`: Fri–Mon span evaluates to **4 days**.
- `BusinessDayCalculationStrategy`: Fri–Mon span evaluates to **2 days** (excludes Sat/Sun).
- Interchangeable strategies injected into `LeaveApplicationService` via constructor injection without altering service code.
- Behavior parity between `MonolithicLeaveProcessor` and refactored `LeaveApplicationService` using `CalendarDayCalculationStrategy`.
- Mockito interaction verification confirming `repository.save` and `notificationSender.send` run only when validation and balance checks pass.
