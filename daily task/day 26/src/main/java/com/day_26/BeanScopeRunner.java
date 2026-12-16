
package com.horizonhr.day26;
import com.horizonhr.day26.PrototypeDemoBean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class BeanScopeRunner implements CommandLineRunner {

    private final NotificationService notificationService;
    private final PrimaryNotificationService primaryNotificationService;
    private final ApplicationContext context;

    public BeanScopeRunner(
            NotificationService notificationService,
            PrimaryNotificationService primaryNotificationService,
            ApplicationContext context) {

        this.notificationService = notificationService;
        this.primaryNotificationService = primaryNotificationService;
        this.context = context;
    }

    @Override
    public void run(String... args) {

        System.out.println("\n===== QUALIFIER DEMO =====");
        notificationService.notifyEmployee(
                "E101", "Your leave request is pending.");

        System.out.println("\n===== PRIMARY DEMO =====");
        primaryNotificationService.notifyEmployee(
                "E102", "Your attendance has been recorded.");

        System.out.println("\n===== SINGLETON SCOPE DEMO =====");

        SingletonDemoBean singleton1 =
                context.getBean(SingletonDemoBean.class);

        SingletonDemoBean singleton2 =
                context.getBean(SingletonDemoBean.class);

        System.out.println("Singleton 1: "
                + System.identityHashCode(singleton1));

        System.out.println("Singleton 2: "
                + System.identityHashCode(singleton2));

        System.out.println("Same singleton object: "
                + (singleton1 == singleton2));

        System.out.println("\n===== PROTOTYPE SCOPE DEMO =====");

        PrototypeDemoBean prototype1 =
                context.getBean(PrototypeDemoBean.class);

        PrototypeDemoBean prototype2 =
                context.getBean(PrototypeDemoBean.class);

        System.out.println("Prototype 1: "
                + System.identityHashCode(prototype1));

        System.out.println("Prototype 2: "
                + System.identityHashCode(prototype2));

        System.out.println("Same prototype object: "
                + (prototype1 == prototype2));
    }
}
