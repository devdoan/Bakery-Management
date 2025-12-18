package honeyjoy.model.employee;

import honeyjoy.model.enums.EmployeeRole;
import honeyjoy.service.SalesReportable;

public class Manager extends Employee implements SalesReportable {

    public Manager(String id, String name, String username, String password) {
        super(id, name, username, password, EmployeeRole.MANAGER);
    }

    @Override
    public boolean hasPermission(String action) {
        // Manager có toàn quyền (True cho mọi hành động quản lý)
        switch (action) {
            case "CREATE_ORDER":        // Bán hàng
            case "VIEW_PRODUCT":
            case "IMPORT_INGREDIENT":   // Nhập kho nguyên liệu
            case "PRODUCE_PRODUCT":     // Sản xuất bánh
            case "MANAGE_BATCH":        // Xóa/Sửa lô hàng (Can thiệp kho)
            case "MANAGE_EMPLOYEE":     // Thêm/Xóa Cashier
            case "VIEW_ALL_REPORTS":    // Xem doanh thu tổng & lợi nhuận
            case "VIEW_PERSONAL_SALES":
                return true;
            default:
                return false;
        }
    }

    @Override
    public String getSalesReport() {
        return "Admin Mode: Truy cập toàn bộ báo cáo doanh thu, chi phí nhập hàng và lợi nhuận.";
    }
}