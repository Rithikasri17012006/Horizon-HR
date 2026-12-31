package com.horizonhr.notification;

/**
 * Notification abstraction allowing Email, Slack, SMS, or test doubles to be swapped freely.
 */
public interface NotificationSender {

    void send(String recipient, String subject, String body);
}
