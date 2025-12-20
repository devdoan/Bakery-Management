package honeyjoy.model.order;

import honeyjoy.model.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class Order {
    protected String orderId;
    protected LocalDateTime orderDate;
    protected String employeeId; // Người tạo đơn
    protected List<OrderDetail> items;
    protected double discount; // Số tiền giảm giá
    protected OrderStatus status;

    public Order(String orderId, String employeeId) {
        this.orderId = orderId;
        this.employeeId = employeeId;
        this.orderDate = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.discount = 0;
    }

    public void addItem(OrderDetail item) {
        this.items.add(item);
    }

    // Tính tổng tiền chưa giảm giá
    public double getSubtotal() {
        double sub = 0;
        for (OrderDetail item : items) {
            sub += item.getLineTotal();
        }
        return sub;
    }

    // Tính tổng tiền cuối cùng
    public double getFinalTotal() {
        return getSubtotal() - discount;
    }

    // Setters
    public void setDiscount(double discount) { this.discount = discount; }
    public void setStatus(OrderStatus status) { this.status = status; }

    // Getters
    public String getOrderId() { return orderId; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public List<OrderDetail> getItems() { return items; }
    public String getEmployeeId() {return employeeId;}
}