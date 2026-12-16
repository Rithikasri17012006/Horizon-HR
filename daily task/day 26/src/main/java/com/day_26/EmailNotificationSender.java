
package com.horizonhr.day26;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class EmailNotificationSender implements NotificationSender {

    @PostConstruct
    public void initialize() {
        System.out.println("[LIFECYCLE] Email sender initialized");
    }

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("[EMAIL] To: " + recipient);
        System.out.println("[EMAIL] Message: " + message);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("[LIFECYCLE] Email sender destroyed");
    }
}
