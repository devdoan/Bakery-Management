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

    // Components - 2 Bộ chọn ngày
    private JComboBox<String> cboFromDay, cboFromMonth, cboFromYear;
    private JComboBox<String> cboToDay, cboToMonth, cboToYear;

    private JComboBox<EmployeeOption> cboEmployee;
    private JTable tblDetails;
    private DefaultTableModel tableModel;
    private JLabel lblTotalRevenue, lblTotalOrders;

    public RevenueView(JFrame parent, OrderManager orderMgr, EmployeeManager empMgr, Employee user) {
        super(parent, "Báo Cáo Doanh Thu Chi Tiết", true);
        this.orderManager = orderMgr;
        this.employeeManager = empMgr;
        this.currentUser = user;

        setSize(1000, 650); // Mở rộng chiều ngang một chút
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initComponents();
        applySecurity();

        // Mặc định load doanh thu hôm nay
        loadRevenueData();

        setVisible(true);
    }

    private void initComponents() {
        // --- 1. HEADER: BỘ LỌC (Thiết kế 2 dòng cho gọn) ---
        JPanel pnlFilterContainer = new JPanel(new GridLayout(2, 1));
        pnlFilterContainer.setBorder(BorderFactory.createMatteBorder(0,0,1,0, Color.LIGHT_GRAY));

        // Dòng 1: Chọn ngày
        JPanel pnlDateFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        pnlDateFilter.setBackground(Color.decode("#ecf0f1"));

        // Tạo dữ liệu ngày tháng
        String[] days = generateNumbers(1, 31);
        String[] months = generateNumbers(1, 12);
        String[] years = generateNumbers(2023, 2030);
        LocalDate today = LocalDate.now();

        // Khởi tạo các combo box
        cboFromDay = new JComboBox<>(days); cboFromMonth = new JComboBox<>(months); cboFromYear = new JComboBox<>(years);
        cboToDay = new JComboBox<>(days);   cboToMonth = new JComboBox<>(months);   cboToYear = new JComboBox<>(years);

        // Set mặc định là ngày hôm nay cho cả 2
        setDatePicker(cboFromDay, cboFromMonth, cboFromYear, today);
        setDatePicker(cboToDay, cboToMonth, cboToYear, today);

        pnlDateFilter.add(new JLabel("Từ ngày:"));
        addDateGroup(pnlDateFilter, cboFromDay, cboFromMonth, cboFromYear);

        pnlDateFilter.add(Box.createHorizontalStrut(20)); // Khoảng cách

        pnlDateFilter.add(new JLabel("Đến ngày:"));
        addDateGroup(pnlDateFilter, cboToDay, cboToMonth, cboToYear);

        // Dòng 2: Chọn nhân viên & Nút bấm
        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        pnlAction.setBackground(Color.decode("#ecf0f1"));

        cboEmployee = new JComboBox<>();
        cboEmployee.setPreferredSize(new Dimension(250, 30));

        JButton btnView = new JButton("XEM BÁO CÁO");
        btnView.setBackground(Color.decode("#2980b9"));
        btnView.setForeground(Color.WHITE);
        btnView.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnView.addActionListener(e -> loadRevenueData());

        pnlAction.add(new JLabel("Nhân viên:"));
        pnlAction.add(cboEmployee);
        pnlAction.add(Box.createHorizontalStrut(20));
        pnlAction.add(btnView);

        pnlFilterContainer.add(pnlDateFilter);
        pnlFilterContainer.add(pnlAction);
        add(pnlFilterContainer, BorderLayout.NORTH);

        // --- 2. CENTER: BẢNG CHI TIẾT ---
        String[] cols = {"Tên Sản Phẩm", "Số Lượng Bán","Đơn Giá", "Doanh Thu (VND)"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tblDetails = new JTable(tableModel);
        tblDetails.setRowHeight(30);
        tblDetails.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tblDetails.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        tblDetails.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        tblDetails.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane scroll = new JScrollPane(tblDetails);
        scroll.setBorder(BorderFactory.createTitledBorder("Chi tiết bán hàng trong khoảng thời gian chọn"));
        add(scroll, BorderLayout.CENTER);

        // --- 3. BOTTOM: TỔNG KẾT ---
        JPanel pnlTotal = new JPanel(new GridLayout(1, 2));
        pnlTotal.setBackground(Color.decode("#fdfefe"));
        pnlTotal.setBorder(new EmptyBorder(15, 20, 15, 20));

        lblTotalOrders = new JLabel("Tổng đơn: 0");
        lblTotalOrders.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        lblTotalRevenue = new JLabel("TỔNG THU: 0 VND");
        lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalRevenue.setForeground(Color.decode("#c0392b"));
        lblTotalRevenue.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlTotal.add(lblTotalOrders);
        pnlTotal.add(lblTotalRevenue);
        add(pnlTotal, BorderLayout.SOUTH);
    }

    // --- LOGIC TẢI DỮ LIỆU ---
    private void loadRevenueData() {
        try {
            // 1. Lấy ngày BẮT ĐẦU
            LocalDate fromDate = getDateFromCombo(cboFromDay, cboFromMonth, cboFromYear);
            // 2. Lấy ngày KẾT THÚC
            LocalDate toDate = getDateFromCombo(cboToDay, cboToMonth, cboToYear);

            // Kiểm tra logic ngày
            if (fromDate.isAfter(toDate)) {
                JOptionPane.showMessageDialog(this, "Ngày bắt đầu không được lớn hơn ngày kết thúc!", "Lỗi ngày tháng", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Lấy nhân viên
            EmployeeOption empOpt = (EmployeeOption) cboEmployee.getSelectedItem();
            String empId = empOpt != null ? empOpt.id : "ALL";

            // 4. Gọi OrderManager tính toán (Hàm mới nhận 2 ngày)
            RevenueReport report = orderManager.getRevenueReport(fromDate, toDate, empId);

            // 5. Hiển thị dữ liệu
            tableModel.setRowCount(0);
            for (Map.Entry<String, double[]> entry : report.productDetails.entrySet()) {
                String prodName = entry.getKey();
                double qty = entry.getValue()[0];
                double revenue = entry.getValue()[1];

                // Tính đơn giá trung bình (Tránh chia cho 0)
                double avgPrice = (qty == 0) ? 0 : (revenue / qty);

                tableModel.addRow(new Object[]{
                        entry.getKey(),
                        String.format("%,.0f", entry.getValue()[0]),
                        String.format("%,.0f", avgPrice),
                        String.format("%,.0f", entry.getValue()[1])
                });
            }

            lblTotalOrders.setText("Tổng số đơn bán được: " + report.totalOrders);
            lblTotalRevenue.setText("TỔNG THU: " + String.format("%,.0f VND", report.totalRevenue));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ngày tháng không hợp lệ (VD: 31/02)!");
        }
    }

    private LocalDate getDateFromCombo(JComboBox<String> d, JComboBox<String> m, JComboBox<String> y) {
        return LocalDate.of(
                Integer.parseInt((String) y.getSelectedItem()),
                Integer.parseInt((String) m.getSelectedItem()),
                Integer.parseInt((String) d.getSelectedItem())
        );
    }

    private void setDatePicker(JComboBox<String> d, JComboBox<String> m, JComboBox<String> y, LocalDate date) {
        d.setSelectedItem(String.valueOf(date.getDayOfMonth()));
        m.setSelectedItem(String.valueOf(date.getMonthValue()));
        y.setSelectedItem(String.valueOf(date.getYear()));
    }

    private void addDateGroup(JPanel p, JComboBox d, JComboBox m, JComboBox y) {
        p.add(d); p.add(new JLabel("/"));
        p.add(m); p.add(new JLabel("/"));
        p.add(y);
    }

    private void applySecurity() {
        cboEmployee.removeAllItems();
        if (currentUser instanceof Manager) {
            cboEmployee.addItem(new EmployeeOption("ALL", "--- Toàn Cửa Hàng ---"));
            for (Employee e : employeeManager.getAllEmployees()) {
                cboEmployee.addItem(new EmployeeOption(e.getId(), e.getName() + " (" + e.getId() + ")"));
            }
            cboEmployee.setEnabled(true);
        } else {
            cboEmployee.addItem(new EmployeeOption(currentUser.getId(), currentUser.getName()));
            cboEmployee.setEnabled(false);
        }
    }

    private String[] generateNumbers(int start, int end) {
        String[] arr = new String[end - start + 1];
        for (int i = 0; i < arr.length; i++) arr[i] = String.valueOf(start + i);
        return arr;
    }

    // Class con hiển thị ComboBox
    static class EmployeeOption {
        String id; String label;
        public EmployeeOption(String id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }
}