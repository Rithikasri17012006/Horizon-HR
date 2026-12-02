# Day 14 — Java Streams

## HCL Task
Rewrite project reports using Java Streams.

## HorizonHR Work
Reviewed the existing Stream-based reporting functionality.

- `AttendanceReportService` uses Streams to filter employees by reporting manager and retrieve their attendance.
- `ConsoleMenu` uses Streams to sort employee reports by name and department.
- Added a unit test to verify that the attendance report service rejects a null employee list.

## Testing
Ran:

```powershell
.\mvnw.cmd clean test
```

**Result:** Build successful.

## Project Contribution
Improved test coverage and verified the reporting functionality used by HorizonHR's manager and employee reports.
