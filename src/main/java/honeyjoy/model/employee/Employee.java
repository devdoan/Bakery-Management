package honeyjoy.model.employee;

import java.time.LocalDate;
import honeyjoy.model.enums.EmployeeRole;

public abstract class Employee {
    protected String id;
    protected String name;

    protected String phoneNumber;
    protected String address;

    protected String username;
    protected String password; // Trong thực tế nên lưu hash, ở đây tạm lưu chuỗi thường để demo
    protected EmployeeRole role;
    protected LocalDate hireDate;
    protected boolean isActive;

    public Employee(String id, String name, String username, String password, EmployeeRole role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
        this.hireDate = LocalDate.now(); // Mặc định ngày vào làm là hôm nay
        this.isActive = true;            // Mặc định là đang hoạt động

        // Mặc định ban đầu để trống, sẽ cập nhật sau
        this.phoneNumber = "";
        this.address = "";
    }

    // Phương thức xác thực đăng nhập
    public boolean authenticate(String inputUsername, String inputPassword) {
        if (!this.isActive) return false; // Nếu nghỉ việc thì không cho đăng nhập
        return this.username.equals(inputUsername) && this.password.equals(inputPassword);
    }

    // Abstract method: Mỗi cấp nhân viên sẽ có quyền hạn khác nhau
    // Ví dụ action: "VIEW_REVENUE", "IMPORT_GOODS", "DELETE_INVOICE"
    public abstract boolean hasPermission(String action);

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getUsername() {return username;}
    public String getPassword() {return password;}
    public EmployeeRole getRole() { return role; }
    public boolean isActive() { return isActive; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress() { return address; }

    // Setters cần thiết
    public void setActive(boolean active) { isActive = active; }
    public void setName(String name) { this.name = name; }
    public void setPassword(String password) { this.password = password; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setAddress(String address) { this.address = address; }
    public void setUsername(String username) {this.username = username;}
}
