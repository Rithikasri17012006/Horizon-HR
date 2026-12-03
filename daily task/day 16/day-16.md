# Day 16 — CompletableFuture

## HCL Task
Implement CompletableFuture usage in the project.

## HorizonHR Implementation
Implemented an asynchronous bulk notification foundation.

### Features
- Processes multiple notification tasks asynchronously.
- Uses CompletableFuture.supplyAsync() to execute tasks.
- Uses CompletableFuture.allOf() to coordinate completion.
- Uses thenApply() to collect results.
- Uses ExecutorService with a fixed thread pool of three workers.

## Files
- NotificationService.java
- ApplicationConfig.java
- NotificationServiceTest.java

## Testing
Executed:

```powershell
.\mvnw.cmd clean test
```

**Result: BUILD SUCCESS**

## Project Contribution
Introduced the foundation for HorizonHR's Notification Service. It can later be integrated with leave approval and other HR workflows.

Note: Notifications are currently simulated; external email delivery is not yet implemented.
