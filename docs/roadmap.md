🗺️ ROADMAP PHÁT TRIỂN HỆ THỐNG BAKERY MANAGEMENT
📌 MỤC TIÊU TỔNG: Xây dựng hệ thống quản lý tiệm bánh đa chức năng
GIAI ĐOẠN 1: XÂY DỰNG MODEL CƠ BẢN (Ưu tiên cao nhất) ⭐⭐⭐⭐⭐
1.1. Employee Module (Quản lý nhân viên)
Mục tiêu: Xây dựng hệ thống phân quyền nhân viên

Class cần tạo:

Employee (abstract)
├── Cashier (Nhân viên thu ngân - cấp thấp)
├── Manager (Quản lý - cấp trung)
└── Admin (Quản trị viên - cấp cao)
Thuộc tính cần có:

id: Mã nhân viên
name: Tên nhân viên
username: Tên đăng nhập
password: Mật khẩu (nên mã hóa)
role: Vai trò (CASHIER, MANAGER, ADMIN)
hireDate: Ngày vào làm
isActive: Còn làm việc hay không
Phương thức cần có:

authenticate(username, password): Xác thực đăng nhập
hasPermission(action): Kiểm tra quyền hạn
getSalesReport(): Báo cáo doanh số cá nhân
File cần tạo:

src/main/java/honeyjoy/model/employee/
├── Employee.java (abstract class)
├── Cashier.java
├── Manager.java
└── Admin.java
1.2. Order Module (Quản lý đơn hàng)
Mục tiêu: Xử lý hóa đơn bán hàng (cả tại chỗ và online)

Class cần tạo:

Order (abstract)
├── InStoreOrder (Đơn bán tại chỗ)
└── OnlineOrder (Đơn online - có giao hàng)
Thuộc tính Order:

orderId: Mã đơn hàng
orderDate: Ngày tạo đơn
employeeId: Nhân viên xử lý
items: List - Danh sách sản phẩm
subtotal: Tổng tiền hàng
discount: Giảm giá
total: Tổng tiền cuối
status: Trạng thái (PENDING, COMPLETED, CANCELLED)
Thuộc tính OnlineOrder (extends Order):

customerName: Tên khách hàng
customerPhone: Số điện thoại
deliveryAddress: Địa chỉ giao hàng
deliveryPersonId: Người giao hàng
deliveryTime: Thời gian giao
deliveryStatus: Trạng thái giao (PREPARING, SHIPPING, DELIVERED)
Class OrderDetail:

product: ISellable (Sản phẩm bán)
quantity: Số lượng
unitPrice: Đơn giá
lineTotal: Thành tiền (quantity × unitPrice)
File cần tạo:

src/main/java/honeyjoy/model/order/
├── Order.java (abstract class)
├── InStoreOrder.java
├── OnlineOrder.java
└── OrderDetail.java
GIAI ĐOẠN 2: XÂY DỰNG SERVICE LAYER (Logic nghiệp vụ) ⭐⭐⭐⭐
2.1. InventoryService
Chức năng:

Quản lý nguyên liệu (nhập/xuất kho)
Quản lý lô sản phẩm (FIFO - First In First Out)
Kiểm tra hạn sử dụng
Tính toán nguyên liệu cần thiết để sản xuất
Phương thức chính:

// Quản lý nguyên liệu
boolean addIngredient(String ingredientId, double quantity)
boolean deductIngredients(Mapstring, recipe)
Listingredient getLowStockIngredients(double threshold)

// Quản lý lô sản phẩm
Listbatch findAvailableBatches(String productId)
boolean allocateStock(String productId, int quantity)
Listbatch findExpiredBatches()
Batch createNewBatch(String productId, int quantity, int shelfLifeDays)
2.2. OrderService
Chức năng:

Tạo đơn hàng
Tính tổng tiền (áp dụng giảm giá)
Trừ kho tự động (gọi InventoryService)
Cập nhật trạng thái đơn hàng
Phương thức chính:

Order createInStoreOrder(String employeeId, Listorderdetail items)
OnlineOrder createOnlineOrder(String employeeId, Listorderdetail items, DeliveryInfo info)
boolean applyDiscount(Order order, double discountPercent)
boolean completeOrder(String orderId)
boolean cancelOrder(String orderId)
2.3. EmployeeService
Chức năng:

Quản lý nhân viên
Xác thực đăng nhập
Thống kê doanh số cá nhân
Phương thức chính:

Employee authenticate(String username, String password)
boolean addEmployee(Employee employee)
Listorder getEmployeeOrders(String employeeId, LocalDate date)
double getEmployeeSales(String employeeId, LocalDate from, LocalDate to)
2.4. ReportService
Chức năng:

Thống kê doanh thu
Báo cáo bán hàng theo sản phẩm/nhân viên/thời gian
Phương thức chính:

double getTotalRevenue(LocalDate from, LocalDate to)
Mapstring, getTopSellingProducts(int limit)
Mapstring, getEmployeeSalesRanking(LocalDate from, LocalDate to)
Listorder getOrdersByDate(LocalDate date)
File cần tạo:

src/main/java/honeyjoy/service/
├── InventoryService.java
├── OrderService.java
├── EmployeeService.java
└── ReportService.java
GIAI ĐOẠN 3: MỞ RỘNG SẢN PHẨM (Cafe) ⭐⭐⭐
3.1. Tạo class Beverage (Đồ uống)
Mục tiêu: Hỗ trợ bán cafe/trà/nước ép

Class cần tạo:

Product (đã có)
├── Cake (đã có)
└── Beverage (mới)
├── Coffee
├── Tea
└── Smoothie
Thuộc tính Beverage:

type: Loại đồ uống (COFFEE, TEA, JUICE)
size: Size (S, M, L)
temperature: Nóng/Lạnh (HOT, COLD)
toppings: List - Topping thêm
File cần tạo:

src/main/java/honeyjoy/model/products/
├── Beverage.java (extends Product)
├── Coffee.java (extends Beverage)
└── Tea.java (extends Beverage)
GIAI ĐOẠN 4: TÍCH HỢP DATABASE ⭐⭐⭐⭐
4.1. Chọn công nghệ
Đề xuất:

SQLite (đơn giản, không cần server) hoặc
MySQL (mạnh mẽ hơn, chuẩn doanh nghiệp)
4.2. Tạo Repository Layer
Chức năng: Lưu trữ và truy xuất dữ liệu từ database

Interface cần tạo:

interface ProductRepository {
Product findById(String id);
Listproduct findAll();
boolean save(Product product);
boolean delete(String id);
}

interface OrderRepository { /* tương tự */ }
interface EmployeeRepository { /* tương tự */ }
interface InventoryRepository { /* tương tự */ }
File cần tạo:

src/main/java/honeyjoy/repository/
├── ProductRepository.java
├── OrderRepository.java
├── EmployeeRepository.java
└── InventoryRepository.java

src/main/java/honeyjoy/repository/impl/ (SQLite implementation)
├── SQLiteProductRepository.java
├── SQLiteOrderRepository.java
└── ...
GIAI ĐOẠN 5: XÂY DỰNG GIAO DIỆN (UI) ⭐⭐⭐
5.1. Chọn công nghệ UI
Đề xuất:

JavaFX (giao diện đẹp, hiện đại)
Swing (cũ hơn nhưng đơn giản)
5.2. Màn hình cần có

1. LoginView - Đăng nhập
2. MainDashboard - Trang chủ (thống kê tổng quan)
3. ProductManagementView - Quản lý sản phẩm
4. InventoryManagementView - Quản lý kho
5. OrderCreationView - Tạo đơn hàng (POS - Point of Sale)
6. OrderHistoryView - Lịch sử đơn hàng
7. EmployeeManagementView - Quản lý nhân viên (Admin only)
8. ReportView - Báo cáo thống kê
   File cần tạo:

src/main/java/honeyjoy/view/
├── LoginView.java
├── MainDashboard.java
├── ProductManagementView.java
└── ...
📋 TỔNG KẾT PRIORITY
Giai đoạn	Tên	Priority	Thời gian ước tính
1	Model cơ bản (Employee, Order)	⭐⭐⭐⭐⭐ CRITICAL	2-3 ngày
2	Service Layer	⭐⭐⭐⭐ HIGH	3-4 ngày
3	Mở rộng sản phẩm (Cafe)	⭐⭐⭐ MEDIUM	1-2 ngày
4	Database Integration	⭐⭐⭐⭐ HIGH	2-3 ngày
5	UI Development	⭐⭐⭐ MEDIUM	5-7 ngày
🚀 BƯỚC TIẾP THEO NGAY BÂY GIỜ
Khuyến nghị: Bắt đầu với GIAI ĐOẠN 1.1 - Employee Module

Lý do:
✅ Là nền tảng cho phân quyền (security)
✅ Cần thiết để tạo Order (mỗi đơn phải có employeeId)
✅ Tương đối độc lập, không phụ thuộc module khác
✅ Dễ test và verify
Action items:
Tạo package honeyjoy.model.employee
Tạo abstract class Employee
Tạo enum Role (CASHIER, MANAGER, ADMIN)
Tạo 3 class con: Cashier, Manager, Admin
Implement authentication cơ bản
Viết unit test
Sau khi hoàn thành Employee → Tiếp tục Order Module → Rồi mới xây Service Layer
