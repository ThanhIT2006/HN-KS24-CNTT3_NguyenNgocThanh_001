package Refactoring.factory;

import Refactoring.notification.*;
import java.util.*;

/**
 * Factory class for creating notification strategy instances
 * Centralizes notification method registration
 */
public class NotificationStrategyFactory {
    private static final Map<String, NotificationStrategy> strategies = new HashMap<>();

    static {
        // Register all available notification methods
        registerStrategy("EMAIL", new EmailNotificationStrategy());
        registerStrategy("SMS", new SmsNotificationStrategy());
        // NEW notification methods can be registered here without modifying OrderService
    }

    public static void registerStrategy(String type, NotificationStrategy strategy) {
        strategies.put(type, strategy);
    }

    public static NotificationStrategy getStrategy(String notificationType) {
        NotificationStrategy strategy = strategies.get(notificationType);
        if (strategy == null) {
            throw new RuntimeException("Notification type not supported: " + notificationType);
        }
        return strategy;
    }
}

