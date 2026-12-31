package com.horizonhr.notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Single Responsibility: Format and send email notifications (simulated in-memory outbox for demo).
 */
public class EmailNotificationSender implements NotificationSender {

    private final List<String> sentMessages = new ArrayList<>();

    @Override
    public void send(String recipient, String subject, String body) {
        sentMessages.add("To: " + recipient + " | Subject: " + subject + " | Body: " + body);
    }

    public List<String> getSentMessages() {
        return List.copyOf(sentMessages);
    }
}
