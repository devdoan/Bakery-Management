package honeyjoy.model.order;

public class InStoreOrder extends Order {
    private String customerName;
    private String customerPhone;

    public InStoreOrder(String orderId, String employeeId, String customerName, String customerPhone) {
        super(orderId, employeeId); // Gọi constructor cha
        this.customerName = customerName;
        this.customerPhone = customerPhone;
    }

    // Getters & Setters
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
}

// Nếu còn thời gian thì có thể phát triển thêm