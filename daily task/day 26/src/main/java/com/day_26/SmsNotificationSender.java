
package com.horizonhr.day26;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationSender implements NotificationSender {

    @PostConstruct
    public void initialize() {
        System.out.println("[LIFECYCLE] SMS sender initialized");
    }

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("[SMS] To: " + recipient);
        System.out.println("[SMS] Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[LIFECYCLE] SMS sender destroyed");
    }
}
