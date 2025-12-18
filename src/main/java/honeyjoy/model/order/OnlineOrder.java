package honeyjoy.model.order;

import honeyjoy.model.enums.DeliveryStatus;

public class OnlineOrder extends Order {
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private DeliveryStatus deliveryStatus;

    public OnlineOrder(String orderId, String employeeId, String customerName,
                       String phone, String address) {
        super(orderId, employeeId);
        this.customerName = customerName;
        this.customerPhone = phone;
        this.deliveryAddress = address;
        this.deliveryStatus = DeliveryStatus.PREPARING;
    }

    // Cập nhật trạng thái giao hàng
    public void setDeliveryStatus(DeliveryStatus status) {
        this.deliveryStatus = status;
    }

    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public String getDeliveryAddress() { return deliveryAddress; }

}