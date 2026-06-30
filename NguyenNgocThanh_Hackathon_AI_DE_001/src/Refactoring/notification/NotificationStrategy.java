package Refactoring.notification;

/**
 * Strategy interface for notification sending
 * Allows adding new notification methods without modifying existing code
 */
public interface NotificationStrategy {
    void sendNotification(String recipient, String message);
    boolean isAvailable(String notificationType);
}

