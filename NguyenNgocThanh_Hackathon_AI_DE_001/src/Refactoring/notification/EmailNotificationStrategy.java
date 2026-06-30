package Refactoring.notification;

/**
 * Concrete implementation for Email notification
 */
public class EmailNotificationStrategy implements NotificationStrategy {
    
    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("Sending email to " + recipient + " about order details...");
        System.out.println("Message: " + message);
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "EMAIL".equals(notificationType);
    }
}

