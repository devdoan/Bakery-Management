package honeyjoy.model.enums;

public enum OrderStatus {
    PENDING,    // Đang chờ xử lý
    CONFIRMED,  // Đã xác nhận (Đã trừ kho)
    COMPLETED,  // Hoàn thành (Đã thanh toán xong)
    CANCELLED   // Đã hủy
}
