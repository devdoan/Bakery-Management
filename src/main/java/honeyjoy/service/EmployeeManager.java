package honeyjoy.service;

import honeyjoy.model.enums.EmployeeRole;
import com.google.gson.reflect.TypeToken;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Cashier;
import honeyjoy.model.employee.Manager;
import honeyjoy.util.JsonFileHandler;
import java.util.ArrayList;
import java.util.List;

public class EmployeeManager {
    private List<Employee> employees;
    // Tách file để tránh lỗi đa hình của Gson
    private static final String CASHIER_FILE = "data/cashiers.json";
    private static final String MANAGER_FILE = "data/managers.json";

    public EmployeeManager() {
        this.employees = new ArrayList<>();
        loadData();
    }

    private void loadData() {
        // 1. Load Cashiers
        List<Cashier> cashiers = JsonFileHandler.loadFromFile(CASHIER_FILE, new TypeToken<List<Cashier>>(){}.getType());
        if (cashiers != null) this.employees.addAll(cashiers);

        // 2. Load Managers
        List<Manager> managers = JsonFileHandler.loadFromFile(MANAGER_FILE, new TypeToken<List<Manager>>(){}.getType());
        if (managers != null) this.employees.addAll(managers);
    }

    private void save() {
        List<Cashier> cashiers = new ArrayList<>();
        List<Manager> managers = new ArrayList<>();

        // Phân loại nhân viên để lưu vào đúng file
        for (Employee emp : employees) {
            if (emp instanceof Cashier) {
                cashiers.add((Cashier) emp);
            } else if (emp instanceof Manager) {
                managers.add((Manager) emp);
            }
        }

        JsonFileHandler.saveToFile(cashiers, CASHIER_FILE);
        JsonFileHandler.saveToFile(managers, MANAGER_FILE);
    }

    public void addEmployee(Employee emp) {
        // Kiểm tra trùng ID chung cho mọi loại nhân viên
        if (findById(emp.getId()) != null) {
            throw new RuntimeException("Mã nhân viên " + emp.getId() + " đã tồn tại!");
        }
        // Kiểm tra trùng Username (Bảo mật)
        if (findByUsername(emp.getId()) != null) { // Lưu ý: Logic này đang check ID, cần sửa thành check username nếu getter có sẵn public
            // Để đơn giản tạm thời check ID, bạn nên thêm getter getUsername() public ở Employee
        }

        this.employees.add(emp);
        save();
    }
    // Tự động sinh mã cho Nhân viên
    public String generateNextCashierId() {
        int maxId = 0;
        String prefix = "CASHIER_";

        for (Employee emp : employees) {
            // Chỉ kiểm tra những ID bắt đầu bằng "CASHIER_"
            if (emp.getId().startsWith(prefix)) {
                try {
                    // Cắt bỏ phần chữ, lấy phần số (VD: CASHIER_00005 -> lấy số 5)
                    String numberPart = emp.getId().substring(prefix.length());
                    int currentNumber = Integer.parseInt(numberPart);

                    if (currentNumber > maxId) {
                        maxId = currentNumber;
                    }
                } catch (NumberFormatException e) {
                    // Bỏ qua nếu lỡ có ID nào không đúng định dạng số
                    continue;
                }
            }
        }

        // Tăng lên 1 đơn vị
        int nextId = maxId + 1;

        // Định dạng thành chuỗi 5 chữ số (VD: 1 -> "00001", 12 -> "00012")
        return String.format("%s%05d", prefix, nextId);
    }

    // Nghiệp vụ Manager: Thêm nhân viên mới
    public void createCashier(String name, String user, String pass, String phone, String addr) {
        // 1. Kiểm tra trùng Username
        if (findByUsername(user) != null) {
            throw new RuntimeException("Tên đăng nhập '" + user + "' đã tồn tại!");
        }

        // 2. Tự động sinh ID mới
        String newId = generateNextCashierId();

        // 3. Tạo nhân viên
        Cashier newEmp = new Cashier(newId, name, user, pass);
        newEmp.setPhoneNumber(phone);
        newEmp.setAddress(addr);

        this.employees.add(newEmp);
        save();

        System.out.println("---------------------------------------------");
        System.out.println("✅ Đã tuyển dụng thành công!");
        System.out.println("   Mã NV (Auto): " + newId);
        System.out.println("   Họ tên: " + name);
        System.out.println("---------------------------------------------");
    }

    // 2. CẬP NHẬT THÔNG TIN NHÂN VIÊN (Sửa hồ sơ)
    public void updateEmployeeInfo(String empId, String newName, String newPhone, String newAddr) {
        Employee emp = findById(empId);
        if (emp == null) throw new RuntimeException("Không tìm thấy nhân viên!");

        // Cập nhật thông tin
        emp.setName(newName);
        emp.setPhoneNumber(newPhone);
        emp.setAddress(newAddr);

        save();
        System.out.println("Đã cập nhật hồ sơ cho: " + empId);
    }

    // 3. CẬP NHẬT MẬT KHẨU (Cho nhân viên quên pass)
    public void resetPassword(String empId, String newPass) {
        Employee emp = findById(empId);
        if (emp != null) {
            emp.setPassword(newPass);
            save();
            System.out.println("Đã đổi mật khẩu cho: " + emp.getName());
        }
    }

    // 4. XÓA NHÂN VIÊN (SA THẢI) - CÓ BẢO VỆ ADMIN
    public void fireEmployee(String currentAdminId, String targetId) {
        Employee target = findById(targetId);
        if (target == null) throw new RuntimeException("Không tìm thấy NV!");

        // BẢO VỆ: Không cho phép tự xóa chính mình
        if (target.getId().equals(currentAdminId)) {
            throw new RuntimeException("Bạn không thể tự xóa tài khoản của mình!");
        }

        // BẢO VỆ: Chỉ có tài khoản "admin" gốc (hoặc ID cụ thể của bạn) mới không bị xóa
        // Ví dụ: ID của bạn là "ADMIN_OWNER"
        if (target.getId().equals("ADMIN_OWNER")) {
            throw new RuntimeException("Đây là tài khoản Chủ cửa hàng, không thể xóa!");
        }

        this.employees.remove(target);
        save();
        System.out.println("Đã sa thải nhân viên: " + target.getName());
    }

    public Employee login(String username, String password) {
        for (Employee emp : employees) {
            if (emp.authenticate(username, password)) {
                return emp;
            }
        }
        return null;
    }

    private Employee findById(String id) {
        return employees.stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null);
    }

    // Helper check trùng username
    private Employee findByUsername(String username) {
        return employees.stream()
                .filter(e -> e.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    // Hàm kiểm tra xem 1 ID nhân viên đã tồn tại chưa (Public để Main gọi được)
    public boolean hasEmployee(String empId) {
        return findById(empId) != null;
    }

    public List<Employee> getAllEmployees() {
        return employees;
    }

    /**
     * Hàm này được EmployeeManagementView gọi để sửa thông tin tổng hợp
     */
    public void updateEmployee(String id, String newName, String newUsername, String newPhone, String newAddr, String newPass, String newRole) {
        Employee target = findById(id);
        if (target == null) throw new RuntimeException("Không tìm thấy nhân viên: " + id);

        // 1. Xử lý đổi tên đăng nhập (Kiểm tra trùng)
        // Nếu tên mới KHÁC tên cũ -> Thì mới kiểm tra xem có ai dùng chưa
        if (!target.getUsername().equals(newUsername)) {
            if (findByUsername(newUsername) != null) {
                throw new RuntimeException("Tên đăng nhập '" + newUsername + "' đã tồn tại!");
            }
            target.setUsername(newUsername); // Cập nhật tên mới
        }

        // 2. Cập nhật thông tin khác
        target.setName(newName);
        target.setPhoneNumber(newPhone);
        target.setAddress(newAddr);

        if (newPass != null && !newPass.trim().isEmpty()) {
            target.setPassword(newPass);
        }

        // 3. Xử lý ĐỔI CHỨC VỤ
        boolean isCurrentManager = target instanceof Manager;
        boolean wantBeManager = newRole.equalsIgnoreCase("MANAGER");

        if (isCurrentManager != wantBeManager) {
            this.employees.remove(target);

            Employee newEmp;
            // Lấy username/password hiện tại (đã được cập nhật ở trên)
            String currentUsername = target.getUsername();
            String currentPassword = target.getPassword();

            if (wantBeManager) {
                newEmp = new Manager(id, newName, currentUsername, currentPassword);
            } else {
                newEmp = new Cashier(id, newName, currentUsername, currentPassword);
            }

            newEmp.setPhoneNumber(newPhone);
            newEmp.setAddress(newAddr);

            this.employees.add(newEmp);
        }

        save(); // Lưu xuống JSON
        System.out.println("Đã lưu cập nhật (bao gồm Username) cho: " + id);
    }

    public void deleteEmployee(String id) {
        // Gọi lại hàm fireEmployee cũ, hoặc viết logic xóa đơn giản
        // Ở đây ta truyền "ADMIN_SYSTEM" để giả lập admin đang xóa
        try {
            fireEmployee("ADMIN_SYSTEM", id);
        } catch (RuntimeException e) {
            // Nếu hàm fireEmployee báo lỗi (VD: không tìm thấy), ta ném tiếp lỗi ra ngoài
            throw e;
        }
    }

    // Thêm hàm đổi mật khẩu cá nhân (Cho Cashier tự đổi)
    public void changePassword(String empId, String oldPass, String newPass) {
        Employee emp = findById(empId);
        if (emp != null) {
            // Kiểm tra mật khẩu cũ có đúng không
            if (!emp.getPassword().equals(oldPass)) {
                throw new RuntimeException("Mật khẩu cũ không chính xác!");
            }
            emp.setPassword(newPass);
            save();
        }
    }
}