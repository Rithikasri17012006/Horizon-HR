# Day 17 – Modern Java Features in HorizonHR

## Objective

Apply modern Java features such as Records, Enums, Switch Expressions, and Text Blocks to improve the readability, maintainability, and type safety of the HorizonHR application.

## 1. Java Records – DTOs

Used Java Records for data-transfer objects (DTOs) in the application.

**LeaveApplication Record – LeaveController**

- Accepts employee ID, start date, end date, leave type, and reason.
- Transfers leave application data from the REST API to the service layer.

**HolidayRequest Record – HolidayController**

- Accepts holiday ID, holiday name, holiday date, and description.
- Transfers holiday creation data to the application.

Records reduce boilerplate code by automatically providing constructors, accessors, and other methods.

## 2. Enums – Leave Status

Created `LeaveStatus.java` to represent the possible states of a leave request.

Values:
- `PENDING`
- `APPROVED`
- `REJECTED`

Updated `LeaveRequest.java` to use `LeaveStatus` instead of a String.

This improves type safety and prevents invalid status values from being assigned accidentally.

## 3. Enums – Attendance Status

Created `AttendanceStatus.java` to represent attendance states.

Values:
- `PRESENT`
- `WEEKEND`

Updated `Attendance.java` to use `AttendanceStatus` instead of a String.

Updated the attendance report test data to use the new enum values.

## 4. Switch Expressions

Implemented switch expressions in both status enums through the `getDescription()` method.

These return meaningful descriptions for each status.

Example:

```java
return switch (this) {
    case PENDING -> "Leave request is awaiting approval";
    case APPROVED -> "Leave request has been approved";
    case REJECTED -> "Leave request has been rejected";
};
```

Switch expressions provide a concise way to return values based on enum constants.

## 5. Text Blocks – Notification Templates

Updated `NotificationService.java` to use Java Text Blocks for notification formatting.

Example:

```java
String notification = """
        HorizonHR Notification
        ----------------------
        Recipient: %s
        Message: %s
        ----------------------
        """.formatted(recipient, message);
```

Text Blocks make multiline notification templates easier to read and maintain.

The existing asynchronous notification preparation functionality was preserved.

## Files Updated

**Modified:**
- `controller/LeaveController.java`
- `model/Attendance.java`
- `model/LeaveRequest.java`
- `service/NotificationService.java`
- `test/service/AttendanceReportServiceTest.java`

**Created:**
- `model/AttendanceStatus.java`
- `model/LeaveStatus.java`

## Testing

Executed the following command:

```powershell
.\mvnw.cmd clean test
```

**Result:** BUILD SUCCESS

All tests passed successfully.

## Outcome

Day 17 introduced modern Java language features into HorizonHR.

These improvements provide:
- Type-safe status management.
- Less boilerplate through Records.
- Cleaner conditional logic through Switch Expressions.
- Readable notification templates through Text Blocks.
- Compatibility with the existing application functionality.

The implementation contributes to making HorizonHR more maintainable and reliable as the application grows.