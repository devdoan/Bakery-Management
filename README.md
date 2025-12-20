# **Dự Án HONEYJOY-BAKERY-MANANGE-SYSTEM**

## Mô tả

Dự án được viết bằng ngôn ngữ JAVA, trên IDE Intellij của JetBrains sử dụng Oracle OpenJDK 25.0.1, với mục đích là thực tập việc làm dự án bằng ngôn ngữ Java, luyện tập tư duy lập trình hướng đối tượng, bảo vệ các nguyên tắc cơ bản của OOP. Dự án được thực hiện có sự tham gia tư vấn và kiểm tra các lỗ hỏng Logic bằng trí tuệ nhân tạo (Gemini 3 Pro, Copilot, Claude...) dưới sự giám sát chặt chẻ kết quả của nhóm lập trình dự án.

Đây là dự án tạo ra một phần mềm quản lí tiệm bánh, quản lí nguyên liệu, nhân viên và doanh số, là ứng dụng desktop được xây dựng giao diện bằng Java Swing với thư viện mở rộng Flatlaf hiện đại hơn, giải quyết nhu cầu số hóa cho việc quản lí tiệm bánh, với khả năng phân quyền trong quản lý, Dự án tuy còn đơn giản nhưng vẫn luôn trong quá trình tiếp tục phát triển và mở rộng. Hiện tại dự án được xây dựng theo mô hình MVC (Model-View-Controller/Service) và lưu dữ liệu bằng file JSON.

> [!NOTE] **Thư viện**
>
> Oracle OpenJDK 25.0.1
>
> flatlaf 3.2.5
>
> gson 2.10.1

## **Tính năng chính**

### 1. 🛒 Bán hàng

* Giao diện trực quan với lưới sản phẩm (Hình ảnh, Tên, Giá, Tồn kho).
* Thêm sản phẩm vào giỏ hàng, tùy chỉnh số lượng.
* Tự động tính tổng tiền.
* **Thanh toán:** Tự động tìm kiếm khách hàng qua SĐT, xuất hóa đơn và trừ kho tự động.

### 2. 📦 Quản lý Kho & Sản phẩm

* Quản lý danh sách bánh, nước và các dịch vụ khác.
* Cập nhật giá bán, công thức (Recipe) cho từng loại bánh.
* **Nhập kho:** Quản lý nguyên liệu đầu vào.
* Cảnh báo khi không đủ hàng để bán.

### 3. 🚀️ Quản lý Nhân sự (Phân quyền)

* **Manager (Quản lý):** Toàn quyền hệ thống (Thêm/Sửa/Xóa nhân viên, Xem báo cáo, Cấu hình cửa hàng).
* **Cashier (Thu ngân):** Chỉ truy cập chức năng bán hàng và xem thông tin cá nhân.
* **Bảo mật:** Đăng nhập an toàn, cơ chế tự động sinh mã nhân viên (Auto-ID), nhân viên có thể tự đổi mật khẩu

### 4. 📊 Báo cáo & Thống kê

* Xem doanh thu theo ngày cụ thể hoặc khoảng thời gian (Từ ngày... Đến ngày...).
* Chi tiết số lượng bán ra của từng món.
* Tính toán đơn giá và tổng doanh thu thực tế.
* Lọc báo cáo theo từng nhân viên hoặc toàn cửa hàng.

## **Cách chạy dự án trên IDEA**

1. Tạo một thư mục dự án trên IDE.
   1. Tái cấu trúc dự án theo cấu trúc:
      ```
      Project_directory/
          ├── data/
          │   └── bills
          ├── lib  
          ├── out  
          ├── src/
          │   └── main/
          │       ├── java/
          │       │   └── honeyjoy/ 
          │       │       ├── model 
          │       │       ├── service
          │       │       ├── util
          │       │       ├── view
          │       │       └── Main.java
          │       └── resources
          └── README.md
      ```
   2. Vào File -> Project Structure -> Mục bên trái ProJect Settings -> Mục Project -> Đưa đường dẫn cho Compiler Output thành Đường dẫn tuyệt đối của tệp "out"
   3. ở phần thư viện (mục lib) -> Project Structure -> Mục bên trái ProJect Settings -> Library bấm dấu cộng ở ô trên cùng, chọn vào 2 thư viện cần thiết đang có trên máy tính (hiện tại đang nằm trong file lib luôn rồi) -> Vào phần Module -> Chuyển qua dependencies chọn dấu tick xanh vào 2 thư viện. (nhớ ok rồi apply cho các bước)
   4. Chuột phải vào tệp java trong src\main\java và Mark Directory as -> Source Root
   5. resources cần được mark as Resource Root

Note: Nhớ vào Project Structure phần Modules bấm vào dấu cộng trên cùng, chọn tệp chứa toàn bộ dự án, nếu dự án chưa được thêm vào project. Phải tải và cài đặt JDK 25 để chạy được code gốc nhé.

Hiện tại còn nhiều file chưa được dùng đến, không phải là không dùng mà là đang được phát triển tiếp tính năng, sẽ hoàn thành trong tương lai ngắn.

Nếu việc thiết lập bằng source gốc có khó khăn thì có một bản thực thi (.exe) cho bạn trải nghiệm: https://drive.google.com/drive/folders/104-z1zs9LDc5v5wNZbN2mq_7XJiGipYl?hl=vi


Chúc mọi người vui! Đoàn Kết!


Nếu cần thiết ***gấp*** thì hãy "La làng lên" ở số điện thoại 0365064577.
