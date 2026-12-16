
package com.horizonhr.day26;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender notificationSender;

    public NotificationService(
            @Qualifier("smsNotificationSender")
            NotificationSender notificationSender) {

        this.notificationSender = notificationSender;
    }

    public void notifyEmployee(String employeeId, String message) {
        notificationSender.sendNotification(employeeId, message);
    }
}
