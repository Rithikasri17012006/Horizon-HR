# HorizonHR — Design Patterns Analysis & Anti-Overengineering Guide

## 1. SRP Violation Identified & Refactored

### Before: `com.horizonhr.before.MonolithicLeaveProcessor`

`MonolithicLeaveProcessor.processLeave(...)` mixes **three unrelated responsibilities** inside a single class:

1. **Validation:** checks required fields, date order, blank reason, and available balance.
2. **Database Access:** writes the leave request into storage (`fakeDatabase.put(...)`).
3. **Email Sending:** formats and dispatches the notification email (`sentEmails.add(...)`).

It also hard-codes calendar-day calculation (`ChronoUnit.DAYS.between(...) + 1`), preventing algorithm substitution or isolated unit testing.

### After: Clean Collaborators + Constructor Injection

| Class / Interface | Single Responsibility |
| --- | --- |
| `LeaveRequestValidator` | Validates request fields and leave balance rules |
| `LeaveRequestRepository` / `InMemoryLeaveRequestRepository` | Persists and retrieves `LeaveRequest` records |
| `NotificationSender` / `EmailNotificationSender` | Formats and dispatches notifications |
| `LeaveDayCalculationStrategy` | Abstraction for interchangeable day-counting algorithms |
| `CalendarDayCalculationStrategy` | Counts all calendar days inclusively (includes weekends) |
| `BusinessDayCalculationStrategy` | Counts weekdays only (excludes Saturday and Sunday) |
| `LeaveApplicationService` | Coordinates workflow using constructor-injected abstractions |

---

## 2. Appropriate HorizonHR Use Cases for Core Design Patterns

| Pattern | Category | Concrete HorizonHR Use Case | Why It Fits |
| --- | --- | --- | --- |
| **Factory** | Creational | `NotificationSenderFactory.getSender(NotificationChannel channel)` returning `EmailNotificationSender`, `SlackNotificationSender`, or `SmsNotificationSender` based on HR policy or environment config. | Centralizes object-creation branching in one place instead of repeating `if/switch` checks across leave and attendance services. |
| **Adapter** | Structural | `ExternalHolidayCalendarAdapter` wrapping a third-party holiday REST SDK (e.g., returning `HolidayDto{dateIso, label}`) to implement HorizonHR's internal `HolidayProvider` interface. | Protects core leave calculation code from vendor API changes and mismatched method signatures or data formats. |
| **Repository** | Architectural / Enterprise | `LeaveRequestRepository` abstracting persistence (`save`, `findById`) so `LeaveApplicationService` is independent of whether data lives in PostgreSQL, MySQL, H2, or an in-memory map. | Keeps business rules clean, testable with mocks, and insulated from SQL/ORM details. |
| **Builder** | Creational | `AttendanceReportQuery.builder().employeeId("HHR-001").month(12).year(2026).includeWeekends(false).build()` for monthly attendance reports with many optional filters. | Avoids telescoping constructors and unreadable boolean parameter lists (`new Report(id, 12, 2026, false, true, null)`). |

---

## 3. Why Introducing a Pattern Without a Real Design Need Hurts Maintainability

Design patterns solve **recurring problems** — they are not checkboxes to add everywhere. Adding a pattern prematurely makes code harder to maintain because:

1. **Unnecessary indirection:** Splitting a simple 10-line helper into `Interface`, `Impl`, `Factory`, and `Builder` forces developers to jump across 4–5 files just to trace one trivial behavior.
2. **Higher cognitive load:** New team members (and reviewers) must decode the abstraction before understanding the actual business rule.
3. **More boilerplate & slower changes:** Adding a single field or behavior change requires updating multiple classes, factories, and mappings instead of one cohesive class.
4. **Harder debugging:** Stack traces and IDE navigation ("Go to Definition") land on abstract interfaces rather than concrete logic.
5. **Speculative generality (YAGNI):** Building extensibility for hypothetical future requirements (e.g., a Strategy for a rule that has only ever had one formula) often guesses the wrong abstraction anyway, forcing a rewrite when the real requirement arrives.

**Practical rule of thumb:** Write clear, direct code first. Introduce a pattern when you feel the actual pain it solves — such as multiple real implementations, growing creation conditionals, external API mismatches, or painful constructor signatures.
