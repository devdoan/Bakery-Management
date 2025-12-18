package honeyjoy.model.employee;

import  honeyjoy.model.enums.EmployeeRole;
import  honeyjoy.service.SalesReportable;

public class Cashier extends Employee implements SalesReportable {

    public Cashier(String id, String name, String username, String password) {
        super(id, name, username, password, EmployeeRole.CASHIER);
    }

    @Override
    public boolean hasPermission(String action){
        // Thu ngân chỉ được bán hàng, xem menu, in hóa đơn
        switch (action){
            case "CREATE_ORDER":
            case "VIEW_PRODUCT":
            case "PRINT_INVOICE":
            case "VIEW_PERSONAL_SALES": //
                return true;
            default:
                return false; //Không được phép nhập kho cũng như là xem doanh thu tổng của cửa hàng
        }
    }

    @Override
    public String getSalesReport() {
        return "Báo cáo: Chỉ xem được doanh số bán hàng cá nhân.";
    }
}
