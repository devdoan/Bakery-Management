package honeyjoy;

import com.formdev.flatlaf.FlatLightLaf; // <--- Thêm import này
import honeyjoy.model.employee.Manager;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.InventoryService;
import honeyjoy.view.LoginView; // <--- Thêm import này

import javax.swing.*;
import java.awt.*;
import java.util.Scanner;

public class Main {

    // ID cố định cho chủ cửa hàng
    private static final String OWNER_ID = "ADMIN_OWNER";

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   HONEYJOY BAKERY SYSTEM (HYBRID MODE)  ");
        System.out.println("=========================================");
        System.out.println("[System] Đang khởi động Backend...");

        // 1. KHỞI ĐỘNG CÁC SERVICE (Load dữ liệu từ file JSON)
        InventoryService inventoryService = new InventoryService();
        EmployeeManager employeeManager = new EmployeeManager();

        System.out.println("[System] Dữ liệu đã được nạp vào RAM.");

        // 2. THIẾT LẬP LẦN ĐẦU (Chạy trong Console)
        // Kiểm tra xem đã có tài khoản chủ cửa hàng chưa
        if (!employeeManager.hasEmployee(OWNER_ID)) {
            System.out.println("\n[Info] Chưa có tài khoản Chủ Cửa Hàng.");
            System.out.println("[Action] Vui lòng NHÌN VÀO CONSOLE để nhập thông tin thiết lập ban đầu:");

            // Gọi hàm nhập liệu từ bàn phím (Code cũ của bạn)
            runConsoleSetup(employeeManager);
        } else {
            System.out.println("\n[Info] Đã tìm thấy tài khoản Chủ Cửa Hàng.");
        }

        // 3. THÔNG BÁO HOÀN TẤT BACKEND
        System.out.println("\n-----------------------------------------");
        System.out.println("[Success] BACKEND ĐÃ SẴN SÀNG!");
        System.out.println("Dữ liệu nhân viên và kho hàng đã được bảo toàn.");
        System.out.println("Đang mở giao diện đăng nhập...");
        System.out.println("-----------------------------------------");

        // 4. KHỞI CHẠY GIAO DIỆN (PHẦN MỚI THÊM VÀO)
        try {
            // Setup giao diện đẹp FlatLaf
            FlatLightLaf.setup();
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        } catch (Exception ex) {
            System.err.println("Lỗi giao diện FlatLaf: " + ex.getMessage());
        }

        // Mở cửa sổ Login trên luồng sự kiện của Swing
        SwingUtilities.invokeLater(() -> {
            // Truyền 2 service đã khởi tạo ở trên vào giao diện
            // (Không tạo mới service nữa để tránh load lại dữ liệu 2 lần)
            LoginView loginView = new LoginView(employeeManager, inventoryService);

            // Nếu trong LoginView bạn chưa có lệnh setVisible(true) thì bỏ comment dòng dưới:
            loginView.setVisible(true);
        });
    }

    /**
     * Hàm nhập liệu từ bàn phím (Console) để tạo Admin
     */
    private static void runConsoleSetup(EmployeeManager empMgr) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("--- THIẾT LẬP TÀI KHOẢN ADMIN (OWNER) ---");

            System.out.print("1. Nhập Họ và Tên: ");
            String name = scanner.nextLine().trim();

            System.out.print("2. Nhập Tên đăng nhập (Username): ");
            String user = scanner.nextLine().trim();

            System.out.print("3. Nhập Mật khẩu (Password): ");
            String pass = scanner.nextLine().trim();

            System.out.print("4. Nhập Số điện thoại: ");
            String phone = scanner.nextLine().trim();

            // Validate đơn giản
            if (user.isEmpty() || pass.isEmpty()) {
                System.err.println("[Error] User/Pass không được để trống! Vui lòng chạy lại.");
                return; // Thoát hàm setup, chương trình sẽ chạy tiếp và mở GUI (nhưng sẽ không login được vì chưa có acc)
            }

            // Tạo và lưu Manager
            Manager owner = new Manager(OWNER_ID, name, user, pass);
            owner.setPhoneNumber(phone);
            owner.setAddress("Trụ sở chính");

            empMgr.addEmployee(owner);

            System.out.println("=> Đã tạo tài khoản thành công! Dữ liệu đã lưu vào data/managers.json");

        } catch (Exception e) {
            System.err.println("[Error] Lỗi khi tạo tài khoản: " + e.getMessage());
        }
    }
}