
package com.horizonhr.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class NotificationService {

    private final Executor notificationExecutor;

    public NotificationService(Executor notificationExecutor) {
        this.notificationExecutor = notificationExecutor;
    }

    public CompletableFuture<List<String>> sendBulkNotifications(
            Map<String, String> notifications) {

        if (notifications == null || notifications.isEmpty()) {
            throw new IllegalArgumentException(
                    "Notifications cannot be empty");
        }

        List<CompletableFuture<String>> futures =
                notifications.entrySet().stream()
                        .map(entry -> CompletableFuture.supplyAsync(() -> {
                            String recipient = entry.getKey();
                            String message = entry.getValue();

                            if (recipient == null || recipient.isBlank()
                                    || message == null || message.isBlank()) {
                                throw new IllegalArgumentException(
                                        "Recipient and message are required");
                            }

                            String notification = """
                                    HorizonHR Notification
                                    ----------------------
                                    Recipient: %s
                                    Message: %s
                                    ----------------------
                                    """.formatted(recipient, message);

                            System.out.println(notification);

                            return "Prepared for " + recipient;

                        }, notificationExecutor))
                        .toList();

        return CompletableFuture.allOf(
                futures.toArray(new CompletableFuture<?>[0]))
                .thenApply(ignored ->
                        futures.stream()
                                .map(CompletableFuture::join)
                                .toList());
    }
}
