package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.order.InStoreOrder;
import honeyjoy.model.order.OrderDetail;
import honeyjoy.model.products.Product;
import honeyjoy.service.InventoryService;
import honeyjoy.service.OrderManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

public class CheckoutView extends JDialog {

    private final InventoryService inventoryService;
    private final OrderManager orderManager;
    private final Employee currentUser;
    private final Map<String, Integer> cart;
    private final SalesView parentView; // Để gọi resetCart sau khi xong

    private JTextField txtPhone;
    private JTextField txtName;
    private JLabel lblTotalMoney;
    private long totalAmount = 0;

    public CheckoutView(SalesView parent, InventoryService inv, OrderManager orderMgr, Employee user, Map<String, Integer> cart) {
        super(parent, "Xác Nhận & Thanh Toán", true); // true = Modal (chặn cửa sổ cha)
        this.parentView = parent;
        this.inventoryService = inv;
        this.orderManager = orderMgr;
        this.currentUser = user;
        this.cart = cart;

        initFrame();
        initComponents();
        this.setVisible(true);
    }

    private void initFrame() {
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
    }

    private void initComponents() {
        // 1. HEADER
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setBackground(Color.decode("#2c3e50"));
        JLabel lblTitle = new JLabel("XÁC NHẬN ĐƠN HÀNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        this.add(headerPanel, BorderLayout.NORTH);

        // 2. CENTER: BẢNG CHI TIẾT + FORM KHÁCH HÀNG
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // -- TRÁI: DANH SÁCH MÓN --
        JPanel pnlList = new JPanel(new BorderLayout());
        pnlList.setBorder(BorderFactory.createTitledBorder("Danh sách sản phẩm"));

        String[] cols = {"Tên Bánh", "Đơn Giá", "SL", "Thành Tiền"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        table.setRowHeight(30);

        // Load data từ Cart
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Product p = inventoryService.getProductById(entry.getKey());
            if (p != null) {
                long cost = (long) (p.getSellPrice() * entry.getValue());
                totalAmount += cost;
                model.addRow(new Object[]{
                        p.getName(),
                        String.format("%,.0f", p.getSellPrice()),
                        entry.getValue(),
                        String.format("%,.0f", (double)cost)
                });
            }
        }
        pnlList.add(new JScrollPane(table), BorderLayout.CENTER);

        // -- PHẢI: THÔNG TIN KHÁCH & TỔNG KẾT --
        JPanel pnlInfo = new JPanel();
        pnlInfo.setLayout(new BoxLayout(pnlInfo, BoxLayout.Y_AXIS));
        pnlInfo.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));

        // Form nhập liệu
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtPhone = new JTextField();
        txtPhone.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập SĐT để tìm...");
        txtName = new JTextField();

        // --- LOGIC TỰ ĐỘNG TÌM KHÁCH HÀNG ---
        txtPhone.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String phone = txtPhone.getText().trim();
                if (!phone.isEmpty()) {
                    String foundName = orderManager.getLatestCustomerNameByPhone(phone);
                    if (!foundName.isEmpty()) {
                        txtName.setText(foundName); // Tự điền tên
                        // Hiệu ứng báo đã tìm thấy (tùy chọn)
                        txtName.setBackground(new Color(220, 255, 220));
                    } else {
                        // Nếu không tìm thấy, có thể reset màu
                        txtName.setBackground(Color.WHITE);
                    }
                }
            }
        });

        gbc.gridx=0; gbc.gridy=0; form.add(new JLabel("Số Điện Thoại:"), gbc);
        gbc.gridx=1; gbc.gridwidth=2; form.add(txtPhone, gbc);

        gbc.gridx=0; gbc.gridy=1; gbc.gridwidth=1; form.add(new JLabel("Tên Khách Hàng:"), gbc);
        gbc.gridx=1; gbc.gridwidth=2; form.add(txtName, gbc);

        // Tổng tiền (Hiển thị to)
        JPanel pnlTotal = new JPanel(new BorderLayout());
        pnlTotal.setBorder(new EmptyBorder(30, 0, 10, 0));
        JLabel lblTotalTitle = new JLabel("TỔNG THANH TOÁN:");
        lblTotalTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        lblTotalMoney = new JLabel(String.format("%,d VND", totalAmount));
        lblTotalMoney.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotalMoney.setForeground(Color.RED);
        lblTotalMoney.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlTotal.add(lblTotalTitle, BorderLayout.WEST);
        pnlTotal.add(lblTotalMoney, BorderLayout.EAST);

        pnlInfo.add(form);
        pnlInfo.add(Box.createVerticalGlue()); // Đẩy xuống dưới
        pnlInfo.add(pnlTotal);

        centerPanel.add(pnlList);
        centerPanel.add(pnlInfo);
        this.add(centerPanel, BorderLayout.CENTER);

        // 3. BOTTOM: BUTTONS
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        bottomPanel.setBackground(Color.WHITE);

        JButton btnCancel = new JButton("Quay Lại");
        btnCancel.addActionListener(e -> dispose());

        JButton btnConfirm = new JButton("XÁC NHẬN & IN HÓA ĐƠN");
        btnConfirm.setBackground(Color.decode("#27ae60"));
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirm.setPreferredSize(new Dimension(250, 50));

        btnConfirm.addActionListener(e -> handlePayment());

        bottomPanel.add(btnCancel);
        bottomPanel.add(btnConfirm);
        this.add(bottomPanel, BorderLayout.SOUTH);
    }

    // --- LOGIC CHỐT ĐƠN ---
    private void handlePayment() {
        if (cart.isEmpty()) return;

        String phone = txtPhone.getText().trim();
        String name = txtName.getText().trim();

        // Validate cơ bản (Bắt buộc nhập tên để in hóa đơn đẹp)
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Tạo Order Object
        String orderId = "INV-" + System.currentTimeMillis(); // Mã hóa đơn tự sinh
        InStoreOrder newOrder = new InStoreOrder(orderId, currentUser.getId(), name, phone);

        // 2. Chuyển items từ Cart vào Order
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Product p = inventoryService.getProductById(entry.getKey());
            if (p != null) {
                // Tạo OrderDetail (Lưu ý: class OrderDetail của bạn cần constructor phù hợp)
                // Giả định bạn có constructor OrderDetail(Product p, int qty)
                OrderDetail item = new OrderDetail(p, entry.getValue());
                newOrder.addItem(item);
            }
        }

        // 3. Gọi Manager xử lý (Trừ kho, Lưu file)
        /*
        try {
            orderManager.createOrder(newOrder);

            // 4. In hóa đơn (Giả lập)
            printInvoiceSimulator(newOrder);

            // 5. Reset và đóng
            JOptionPane.showMessageDialog(this, "Thanh toán thành công!\nĐã lưu đơn và trừ kho.");
            parentView.resetCartPublic(); // Cần sửa SalesView để public hàm này
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thanh toán: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
        */

        // 3. Gọi Manager xử lý (Trừ kho, Lưu file)
        try {
            orderManager.createOrder(newOrder);

            // --- [CẬP NHẬT] XUẤT FILE HÓA ĐƠN TXT ---
            honeyjoy.util.BillPrinter.exportBill(newOrder, currentUser.getName());
            // ----------------------------------------

            // 5. Reset và đóng
            JOptionPane.showMessageDialog(this,
                    "Thanh toán thành công!\nHóa đơn đã được in ra thư mục '/bills'.");

            parentView.resetCartPublic();
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thanh toán: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printInvoiceSimulator(InStoreOrder order) {
        System.out.println("========= HONEYJOY INVOICE =========");
        System.out.println("Mã Đơn: " + order.getOrderId());
        System.out.println("Ngày: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        System.out.println("Khách hàng: " + order.getCustomerName() + " (" + order.getCustomerPhone() + ")");
        System.out.println("------------------------------------");
        for (OrderDetail item : order.getItems()) {
            System.out.println(item.getProductName() + " x" + item.getQuantity() + "\t" + item.getLineTotal());
        }
        System.out.println("------------------------------------");
        System.out.println("TỔNG CỘNG: " + String.format("%,.0f VND", order.getFinalTotal()));
        System.out.println("====================================");
    }
}