
package com.horizonhr.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    @Test
    void shouldProcessMultipleNotificationsAsynchronously() {

        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            NotificationService notificationService =
                    new NotificationService(executor);

            Map<String, String> notifications = Map.of(
                    "arun@example.com", "Your leave is approved",
                    "priya@example.com", "Your leave is approved",
                    "hr@example.com", "A leave request was approved"
            );

            List<String> results = notificationService
                    .sendBulkNotifications(notifications)
                    .join();

            assertEquals(3, results.size());

            assertTrue(results.contains(
                    "Prepared for arun@example.com"));

            assertTrue(results.contains(
                    "Prepared for priya@example.com"));

            assertTrue(results.contains(
                    "Prepared for hr@example.com"));

        } finally {
            executor.shutdown();
        }
    }

    @Test
    void shouldRejectEmptyNotificationList() {

        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            NotificationService notificationService =
                    new NotificationService(executor);

            assertThrows(IllegalArgumentException.class,
                    () -> notificationService.sendBulkNotifications(
                            Map.of()));

        } finally {
            executor.shutdown();
        }
    }
}
