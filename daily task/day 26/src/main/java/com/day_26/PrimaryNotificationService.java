
package com.horizonhr.day26;

import org.springframework.stereotype.Service;

@Service
public class PrimaryNotificationService {

    private final NotificationSender notificationSender;

    public PrimaryNotificationService(NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public void notifyEmployee(String employeeId, String message) {
        notificationSender.sendNotification(employeeId, message);
    }
}
