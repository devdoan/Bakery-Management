package honeyjoy.view;

import honeyjoy.util.RevenueReport;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Manager;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.OrderManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.Map;

public class RevenueView extends JDialog {

    private final OrderManager orderManager;
    private final EmployeeManager employeeManager;
    private final Employee currentUser;

    // Components
    private JComboBox<String> cboDay, cboMonth, cboYear;
    private JComboBox<EmployeeOption> cboEmployee; // Wrapper để lưu ID và Tên
    private JTable tblDetails;
    private DefaultTableModel tableModel;
    private JLabel lblTotalRevenue, lblTotalOrders;

    public RevenueView(JFrame parent, OrderManager orderMgr, EmployeeManager empMgr, Employee user) {
        super(parent, "Báo Cáo Doanh Thu Chi Tiết", true);
        this.orderManager = orderMgr;
        this.employeeManager = empMgr;
        this.currentUser = user;

        setSize(900, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
        applySecurity(); // Xử lý phân quyền

        // Mặc định load doanh thu hôm nay
        loadRevenueData();

        setVisible(true);
    }

    private void initComponents() {
        // --- 1. HEADER: BỘ LỌC ---
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pnlFilter.setBackground(Color.decode("#ecf0f1"));
        pnlFilter.setBorder(BorderFactory.createMatteBorder(0,0,1,0, Color.LIGHT_GRAY));

        // Chọn ngày
        LocalDate today = LocalDate.now();
        cboDay = new JComboBox<>(generateNumbers(1, 31));
        cboMonth = new JComboBox<>(generateNumbers(1, 12));
        cboYear = new JComboBox<>(generateNumbers(2023, 2030));

        cboDay.setSelectedItem(String.valueOf(today.getDayOfMonth()));
        cboMonth.setSelectedItem(String.valueOf(today.getMonthValue()));
        cboYear.setSelectedItem(String.valueOf(today.getYear()));

        // Chọn nhân viên
        cboEmployee = new JComboBox<>();
        cboEmployee.setPreferredSize(new Dimension(200, 30));

        JButton btnView = new JButton("XEM BÁO CÁO");
        btnView.setBackground(Color.decode("#2980b9"));
        btnView.setForeground(Color.WHITE);
        btnView.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnView.addActionListener(e -> loadRevenueData());

        pnlFilter.add(new JLabel("Ngày:"));
        pnlFilter.add(cboDay);
        pnlFilter.add(new JLabel("/"));
        pnlFilter.add(cboMonth);
        pnlFilter.add(new JLabel("/"));
        pnlFilter.add(cboYear);

        pnlFilter.add(Box.createHorizontalStrut(20));
        pnlFilter.add(new JLabel("Nhân viên:"));
        pnlFilter.add(cboEmployee);
        pnlFilter.add(btnView);

        add(pnlFilter, BorderLayout.NORTH);

        // --- 2. CENTER: BẢNG CHI TIẾT ---
        String[] cols = {"Tên Sản Phẩm", "Số Lượng Bán", "Doanh Thu (VND)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override // Không cho sửa bảng
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblDetails = new JTable(tableModel);
        tblDetails.setRowHeight(30);
        tblDetails.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Căn phải cho cột tiền
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tblDetails.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        tblDetails.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        JScrollPane scroll = new JScrollPane(tblDetails);
        scroll.setBorder(BorderFactory.createTitledBorder("Chi tiết bán hàng theo món"));
        add(scroll, BorderLayout.CENTER);

        // --- 3. BOTTOM: TỔNG KẾT ---
        JPanel pnlTotal = new JPanel(new GridLayout(1, 2));
        pnlTotal.setBackground(Color.decode("#fdfefe"));
        pnlTotal.setBorder(new EmptyBorder(15, 20, 15, 20));

        lblTotalOrders = new JLabel("Tổng đơn: 0");
        lblTotalOrders.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        lblTotalRevenue = new JLabel("TỔNG DOANH THU: 0 VND");
        lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalRevenue.setForeground(Color.decode("#c0392b"));
        lblTotalRevenue.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlTotal.add(lblTotalOrders);
        pnlTotal.add(lblTotalRevenue);
        add(pnlTotal, BorderLayout.SOUTH);
    }

    // --- LOGIC PHÂN QUYỀN ---
    private void applySecurity() {
        cboEmployee.removeAllItems();

        if (currentUser instanceof Manager) {
            // Nếu là Quản lý: Thấy toàn bộ + List nhân viên
            cboEmployee.addItem(new EmployeeOption("ALL", "--- Toàn Cửa Hàng ---"));
            for (Employee e : employeeManager.getAllEmployees()) {
                cboEmployee.addItem(new EmployeeOption(e.getId(), e.getName() + " (" + e.getId() + ")"));
            }
            cboEmployee.setEnabled(true);
        } else {
            // Nếu là Nhân viên: Chỉ thấy bản thân
            cboEmployee.addItem(new EmployeeOption(currentUser.getId(), currentUser.getName()));
            cboEmployee.setEnabled(false); // Không cho chọn người khác
        }
    }

    // --- LOGIC TẢI DỮ LIỆU ---
    private void loadRevenueData() {
        try {
            // 1. Lấy ngày từ combo box
            int d = Integer.parseInt((String) cboDay.getSelectedItem());
            int m = Integer.parseInt((String) cboMonth.getSelectedItem());
            int y = Integer.parseInt((String) cboYear.getSelectedItem());
            LocalDate selectedDate = LocalDate.of(y, m, d);

            // 2. Lấy nhân viên cần xem
            EmployeeOption empOpt = (EmployeeOption) cboEmployee.getSelectedItem();
            String empId = empOpt.id;

            // 3. Gọi OrderManager tính toán
            RevenueReport report = orderManager.getRevenueReport(selectedDate, empId);

            // 4. Đổ dữ liệu ra bảng
            tableModel.setRowCount(0); // Xóa bảng cũ
            for (Map.Entry<String, double[]> entry : report.productDetails.entrySet()) {
                String prodName = entry.getKey();
                double qty = entry.getValue()[0];
                double revenue = entry.getValue()[1];

                tableModel.addRow(new Object[]{
                        prodName,
                        String.format("%,.0f", qty),
                        String.format("%,.0f", revenue)
                });
            }

            // 5. Cập nhật tổng
            lblTotalOrders.setText("Tổng số đơn bán được: " + report.totalOrders);
            lblTotalRevenue.setText("TỔNG THU: " + String.format("%,.0f VND", report.totalRevenue));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ngày tháng không hợp lệ (VD: 31/02)!");
        }
    }

    // Helper tạo mảng số string
    private String[] generateNumbers(int start, int end) {
        String[] arr = new String[end - start + 1];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = String.valueOf(start + i);
        }
        return arr;
    }

    // Class con để hiển thị trong ComboBox đẹp hơn
    static class EmployeeOption {
        String id;
        String label;

        public EmployeeOption(String id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}