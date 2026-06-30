/**
 * Represents a completed order
 */
public class Order {
    private User user;
    private double totalAmount;
    private String status;
    
    public Order(User user, double totalAmount, String status) {
        this.user = user;
        this.totalAmount = totalAmount;
        this.status = status;
    }
    
    public User getUser() {
        return user;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public String getStatus() {
        return status;
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "user=" + user.getEmail() +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                '}';
    }
}

