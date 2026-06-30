package Refactoring.notification;

/**
 * EXAMPLE: How to add a new notification method (e.g., Telegram notification)
 *
 * To add this new notification method, we ONLY need to:
 * 1. Create this new class (no modification to existing code)
 * 2. Register it in NotificationStrategyFactory
 *
 * The core OrderService logic remains UNCHANGED
 */
public class TelegramNotificationStrategy implements NotificationStrategy {

    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("Sending Telegram message to " + recipient + " about order details...");
        System.out.println("Message: " + message);
    }

    @Override
    public boolean isAvailable(String notificationType) {
        return "TELEGRAM".equals(notificationType);
    }
}

