package honeyjoy.model.order;

public class InStoreOrder extends Order {
    // Thêm 2 biến này để lưu thông tin khách
    private String customerName;
    private String customerPhone;

    // Cập nhật Constructor để nhận 4 tham số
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