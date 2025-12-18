package honeyjoy.view;

import honeyjoy.model.employee.Cashier;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Manager;
import honeyjoy.service.EmployeeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EmployeeManagementView extends JDialog {

    private final EmployeeManager employeeManager;
    private JTable table;
    private DefaultTableModel model;

    public EmployeeManagementView(JFrame parent, EmployeeManager manager) {
        super(parent, "Quản Lý Nhân Sự", true);
        this.employeeManager = manager;

        setSize(900, 600); // Tăng kích thước để hiển thị đủ cột
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
        loadTableData();
        setVisible(true);
    }

    private void initComponents() {
        // --- CENTER: BẢNG DANH SÁCH ---
        // Thêm cột Username và Địa chỉ vào bảng
        String[] cols = {"Mã NV", "Họ Tên", "Username", "SĐT", "Địa Chỉ", "Chức Vụ"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(25);

        // Chỉnh độ rộng cột cho đẹp
        table.getColumnModel().getColumn(0).setPreferredWidth(80);  // Mã NV
        table.getColumnModel().getColumn(1).setPreferredWidth(150); // Họ tên
        table.getColumnModel().getColumn(4).setPreferredWidth(200); // Địa chỉ

        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- BOTTOM: NÚT CHỨC NĂNG ---
        JPanel pnlBot = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnAdd = new JButton("Thêm Nhân Viên");
        JButton btnEdit = new JButton("Sửa Thông Tin");
        JButton btnDel = new JButton("Xóa (Sa thải)");

        // Style nút
        btnAdd.setBackground(new Color(46, 204, 113)); btnAdd.setForeground(Color.WHITE);
        btnEdit.setBackground(new Color(52, 152, 219)); btnEdit.setForeground(Color.WHITE);
        btnDel.setBackground(new Color(231, 76, 60));   btnDel.setForeground(Color.WHITE);

        pnlBot.add(btnAdd);
        pnlBot.add(btnEdit);
        pnlBot.add(btnDel);
        add(pnlBot, BorderLayout.SOUTH);

        // --- SỰ KIỆN ---
        btnAdd.addActionListener(e -> showEditor(null));

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần sửa!");
                return;
            }
            String id = (String) table.getValueAt(row, 0);
            Employee emp = employeeManager.getAllEmployees().stream()
                    .filter(x -> x.getId().equals(id)).findFirst().orElse(null);
            showEditor(emp);
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            String id = (String) table.getValueAt(row, 0);
            String name = (String) table.getValueAt(row, 1);

            if (JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa: " + name + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    employeeManager.deleteEmployee(id);
                    loadTableData();
                    JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                }
            }
        });
    }

    private void loadTableData() {
        model.setRowCount(0);
        for (Employee e : employeeManager.getAllEmployees()) {
            String role = (e instanceof Manager) ? "Quản Lý" : "Thu Ngân";
            // Hiển thị đầy đủ thông tin
            model.addRow(new Object[]{
                    e.getId(),
                    e.getName(),
                    e.getUsername(),
                    e.getPhoneNumber(),
                    e.getAddress(),
                    role
            });
        }
    }

    // --- FORM NHẬP LIỆU (ADD/EDIT) ---
    private void showEditor(Employee emp) {
        String title = (emp == null ? "Tuyển Dụng Nhân Viên Mới" : "Cập Nhật Hồ Sơ");
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(500, 550); // Form dài hơn để chứa đủ trường
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        // Header
        JLabel lblHeader = new JLabel(title.toUpperCase(), JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(15,0,15,0));
        dlg.add(lblHeader, BorderLayout.NORTH);

        // Body
        JPanel pnlForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Init Data
        String initId = (emp != null) ? emp.getId() : employeeManager.generateNextCashierId();

        // Components - THÊM ĐẦY ĐỦ CÁC TRƯỜNG
        JTextField txtId = new JTextField(initId);
        JTextField txtName = new JTextField(emp == null ? "" : emp.getName());
        JTextField txtUser = new JTextField(emp == null ? "" : emp.getUsername()); // Username
        JTextField txtPhone = new JTextField(emp == null ? "" : emp.getPhoneNumber());
        JTextField txtAddr = new JTextField(emp == null ? "" : emp.getAddress());   // Address
        JTextField txtPass = new JTextField(""); // Pass để trống

        String[] roles = {"CASHIER", "MANAGER"};
        JComboBox<String> cboRole = new JComboBox<>(roles);
        if (emp != null) cboRole.setSelectedItem(emp instanceof Manager ? "MANAGER" : "CASHIER");

        // Logic khóa ID & Username khi sửa
        if (emp != null) {
            txtId.setEditable(false);
            txtId.setBackground(new Color(230,230,230));
            // Thường username cũng không cho sửa, nhưng nếu bạn muốn sửa thì cứ để true
            // txtUser.setEditable(false);
        }

        // Add rows (Helper function để code gọn)
        int y = 0;
        addFormRow(pnlForm, gbc, y++, "Mã Nhân Viên:", txtId);
        addFormRow(pnlForm, gbc, y++, "Họ và Tên:", txtName);
        addFormRow(pnlForm, gbc, y++, "Tên Đăng Nhập:", txtUser); // <--- Mới
        addFormRow(pnlForm, gbc, y++, "Số Điện Thoại:", txtPhone);
        addFormRow(pnlForm, gbc, y++, "Địa Chỉ:", txtAddr);       // <--- Mới
        addFormRow(pnlForm, gbc, y++, "Mật Khẩu Mới:", txtPass);
        addFormRow(pnlForm, gbc, y++, "Chức Vụ:", cboRole);

        dlg.add(pnlForm, BorderLayout.CENTER);

        // Buttons
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnSave = new JButton("LƯU THÔNG TIN");
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(150, 40));

        btnSave.addActionListener(e -> {
            try {
                // Lấy dữ liệu
                String id = txtId.getText().trim();
                String name = txtName.getText().trim();
                String user = txtUser.getText().trim();
                String phone = txtPhone.getText().trim();
                String addr = txtAddr.getText().trim();
                String pass = txtPass.getText().trim();
                String role = (String) cboRole.getSelectedItem();

                // Validate
                if (id.isEmpty() || name.isEmpty() || user.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Vui lòng nhập ID, Tên và Username!");
                    return;
                }

                if (emp == null) {
                    // === THÊM MỚI ===
                    if (pass.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Cần mật khẩu cho nhân viên mới!"); return; }

                    Employee newE;
                    // Tạo đối tượng với Username nhập vào
                    if (role.equals("MANAGER")) newE = new Manager(id, name, user, pass);
                    else newE = new Cashier(id, name, user, pass);

                    newE.setPhoneNumber(phone);
                    newE.setAddress(addr); // Set địa chỉ

                    employeeManager.addEmployee(newE);
                } else {
                    // === CẬP NHẬT ===
                    // Gọi hàm updateEmployee với đầy đủ 6 tham số (SỬA LỖI CHÍNH Ở ĐÂY)
                    employeeManager.updateEmployee(id, name, user, phone, addr, pass, role);
                }

                loadTableData();
                dlg.dispose();
                JOptionPane.showMessageDialog(this, "Thành công!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Lỗi: " + ex.getMessage());
            }
        });

        pnlBtn.add(btnSave);
        dlg.add(pnlBtn, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, int y, String label, JComponent cmp) {
        gbc.gridx=0; gbc.gridy=y;
        p.add(new JLabel(label), gbc);
        gbc.gridx=1; gbc.gridy=y;
        cmp.setPreferredSize(new Dimension(250, 30));
        p.add(cmp, gbc);
    }
}