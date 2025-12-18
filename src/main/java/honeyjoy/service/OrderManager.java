package honeyjoy.service;

import com.google.gson.reflect.TypeToken;
import honeyjoy.model.enums.DeliveryStatus;
import honeyjoy.model.enums.OrderStatus;
import honeyjoy.model.order.*;
import honeyjoy.model.products.Product;
import honeyjoy.util.JsonFileHandler;
import honeyjoy.util.RevenueReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderManager {
    private List<Order> orders;
    private InventoryService inventoryService; // Cần kết nối kho để trừ hàng
    private static final String ORDER_FILE = "data/orders.json";

    public OrderManager(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        this.orders = new ArrayList<>();
        loadOrders();
    }

    // 1. TẠO ĐƠN HÀNG MỚI
    public void createOrder(Order order) {
        // Kiểm tra tồn kho trước
        for (OrderDetail item : order.getItems()) {
            Product p = inventoryService.getProductById(item.getProductId());
            if (p != null) {
                // Nếu kho không đủ -> Báo lỗi ngay
                if (!inventoryService.checkStockForSale(p, item.getQuantity())) {
                    throw new RuntimeException("Sản phẩm " + p.getName() + " không đủ hàng!");
                }
            }
        }

        // Nếu đủ hàng -> Trừ kho ngay lập tức
        for (OrderDetail item : order.getItems()) {
            Product p = inventoryService.getProductById(item.getProductId());
            if (p != null) {
                inventoryService.deductProductStockForSale(p, item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CONFIRMED);
        this.orders.add(order);
        saveOrders();
        System.out.println("Tạo đơn hàng thành công: " + order.getOrderId());
    }

    // 2. XỬ LÝ GIAO HÀNG THẤT BẠI (ONLINE)
    public void handleFailedDelivery(String orderId) {
        Order order = findOrderById(orderId);

        if (order instanceof OnlineOrder) {
            OnlineOrder onlineOrder = (OnlineOrder) order;

            // Cập nhật trạng thái
            onlineOrder.setDeliveryStatus(DeliveryStatus.FAILED);
            onlineOrder.setStatus(OrderStatus.CANCELLED);

            System.out.println("Đơn hàng " + orderId + " giao thất bại.");

            // LOGIC QUAN TRỌNG: CÓ NHẬP LẠI KHO KHÔNG?
            // Với tiệm bánh: Mặc định là KHÔNG nhập lại (Hủy bỏ bánh).
            // Code dừng ở đây, không gọi inventoryService.addProductStock().
            // Tiền hàng coi như mất (Loss).

            saveOrders();
        }
    }

    // 3. TÍNH DOANH THU (Để làm báo cáo sau này)
    public double calculateRevenue(LocalDate date) {
        double total = 0;
        for (Order order : orders) {
            // Chỉ tính đơn hoàn thành và đúng ngày
            if (order.getStatus() == OrderStatus.COMPLETED &&
                    order.getOrderDate().toLocalDate().equals(date)) {
                total += order.getFinalTotal();
            }
        }
        return total;
    }

    private Order findOrderById(String id) {
        return orders.stream().filter(o -> o.getOrderId().equals(id)).findFirst().orElse(null);
    }

    // Lưu ý: Lưu file Order có tính đa hình (InStore/Online) cũng cần tách file hoặc dùng Adapter
    // Để đơn giản, bạn có thể lưu chung 1 file nếu cấu hình Gson tốt, hoặc tách 2 file như Employee.
    private void saveOrders() {
        // Tạm thời lưu chung, bạn tự tách file nếu cần nhé
        JsonFileHandler.saveToFile(orders, ORDER_FILE);
    }

    private void loadOrders() {
        // Vì hiện tại chủ yếu dùng InStoreOrder, ta sẽ load dưới dạng list InStoreOrder
        // Nếu sau này Json lẫn lộn cả Online và InStore, Gson sẽ cần cấu hình phức tạp hơn.
        List<InStoreOrder> loadedData = JsonFileHandler.loadFromFile(
                ORDER_FILE,
                new TypeToken<List<InStoreOrder>>(){}.getType()
        );

        if (loadedData != null) {
            this.orders.addAll(loadedData);
            System.out.println("Đã tải lịch sử đơn hàng: " + loadedData.size() + " đơn.");
        }
    }

    // --- [MỚI] TÌM TÊN KHÁCH HÀNG THEO SĐT (LẤY ĐƠN MỚI NHẤT) ---
    public String getLatestCustomerNameByPhone(String phone) {
        if (phone == null || phone.isEmpty()) return "";

        // Duyệt ngược từ cuối danh sách (đơn mới nhất) về đầu
        for (int i = orders.size() - 1; i >= 0; i--) {
            Order order = orders.get(i);

            // Kiểm tra InStoreOrder
            if (order instanceof InStoreOrder) {
                InStoreOrder iso = (InStoreOrder) order;
                if (phone.equals(iso.getCustomerPhone())) {
                    return iso.getCustomerName();
                }
            }
            // Kiểm tra OnlineOrder (nếu khách từng mua online)
            else if (order instanceof OnlineOrder) {
                OnlineOrder oo = (OnlineOrder) order;
                if (phone.equals(oo.getCustomerPhone())) {
                    return oo.getCustomerName(); // OnlineOrder gọi là getCustomerName
                }
            }
        }
        return ""; // Không tìm thấy
    }

    // --- [MỚI] TÍNH TOÁN DOANH THU ---
    public RevenueReport getRevenueReport(LocalDate fromDate, LocalDate toDate, String employeeId) {
        RevenueReport report = new RevenueReport();

        for (Order order : orders) {
            // 1. Chỉ tính đơn đã bán thành công
            if (order.getStatus() == OrderStatus.CANCELLED) continue;

            // 2. [QUAN TRỌNG] Lọc theo khoảng thời gian
            LocalDate orderDate = order.getOrderDate().toLocalDate();

            // Nếu ngày đơn < ngày bắt đầu HOẶC ngày đơn > ngày kết thúc -> Bỏ qua
            if (orderDate.isBefore(fromDate) || orderDate.isAfter(toDate)) {
                continue;
            }

            // 3. Lọc theo nhân viên
            if (employeeId != null && !employeeId.equals("ALL")) {
                if (order instanceof InStoreOrder) {
                    String sellerId = ((InStoreOrder) order).getEmployeeId();
                    if (!sellerId.equals(employeeId)) continue;
                } else {
                    continue; // Đơn Online không tính cho nhân viên tại quầy
                }
            }

            // 4. Cộng dồn dữ liệu
            report.totalRevenue += order.getFinalTotal();
            report.totalOrders++;

            for (OrderDetail item : order.getItems()) {
                report.addProductSales(
                        item.getProductName(),
                        item.getQuantity(),
                        item.getLineTotal()
                );
            }
        }
        return report;
    }
}