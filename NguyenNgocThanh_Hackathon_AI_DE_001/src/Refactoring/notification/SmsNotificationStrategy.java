package Refactoring.notification;

/**
 * Concrete implementation for SMS notification
 * NEW FEATURE: Can be added without modifying OrderService
 */
public class SmsNotificationStrategy implements NotificationStrategy {
    
    @Override
    public void sendNotification(String recipient, String message) {
        System.out.println("Sending SMS to " + recipient + " about order details...");
        System.out.println("Message: " + message);
    }
    
    @Override
    public boolean isAvailable(String notificationType) {
        return "SMS".equals(notificationType);
    }
}

