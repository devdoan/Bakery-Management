package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Manager;
import honeyjoy.model.products.Product;
import honeyjoy.model.products.TangibleProduct;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.InventoryService;
import honeyjoy.service.OrderManager;

import javax.imageio.ImageIO;
import java.io.File;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SalesView extends JFrame {

    // --- MÀU SẮC CHỦ ĐẠO ---
    private static final Color BRAND_COLOR = Color.decode("#d72638");
    private static final Color BG_COLOR = Color.decode("#f5f6fa");

    // --- DỮ LIỆU & SERVICE ---
    private final Employee currentUser;
    private final EmployeeManager employeeManager;
    private final InventoryService inventoryService;

    // Giỏ hàng
    private final Map<String, Integer> shoppingCart = new HashMap<>();

    // --- COMPONENTS ---
    private JPanel productGridPanel;
    private JLabel lblCartStatus;

    private final OrderManager orderManager; // <--- Thêm biến này

    public SalesView(Employee user, EmployeeManager empMgr, InventoryService invService) {
        this.currentUser = user;
        this.employeeManager = empMgr;
        this.inventoryService = invService;

        this.orderManager = new OrderManager(invService);

        initFrame();
        initComponents();
        loadProductsToGrid();
        this.setVisible(true);
    }

    private void initFrame() {
        setTitle("HoneyJoy POS - " + currentUser.getName());
        setSize(1300, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void initComponents() {
        // =====================================================================
        // 1. NAVBAR
        // =====================================================================
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(BRAND_COLOR);
        navbar.setPreferredSize(new Dimension(getWidth(), 60));
        navbar.setBorder(new EmptyBorder(0, 20, 0, 20));

        // --- GÓC TRÁI ---
        JPanel userInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        userInfoPanel.setOpaque(false);

        boolean isManager = (currentUser instanceof Manager);
        String roleLabel = isManager ? "MANAGER" : "CASHIER";

        JLabel lblAvatar = new JLabel(roleLabel.substring(0, 1));
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAvatar.setForeground(BRAND_COLOR);
        lblAvatar.setOpaque(true);
        lblAvatar.setBackground(Color.WHITE);
        lblAvatar.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatar.setPreferredSize(new Dimension(32, 32));
        lblAvatar.putClientProperty(FlatClientProperties.STYLE, "arc: 999");

        JLabel lblUserInfo = new JLabel(currentUser.getName().toUpperCase() + " | " + roleLabel);
        lblUserInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUserInfo.setForeground(Color.WHITE);

        userInfoPanel.add(lblAvatar);
        userInfoPanel.add(lblUserInfo);
        navbar.add(userInfoPanel, BorderLayout.WEST);

        // --- GÓC PHẢI: MENU ---
        JMenuBar menuBar = new JMenuBar();
        menuBar.setOpaque(false);
        menuBar.setBorder(null);

        String menuTitle = isManager ? "  QUẢN LÝ CỬA HÀNG  ▼  " : "  CHỨC NĂNG  ▼  ";
        JMenu menuMain = new JMenu(menuTitle);
        styleMenu(menuMain);

        // MENU MANAGER
        if (isManager) {
            JMenuItem itemStaff = new JMenuItem("Quản lý Nhân Viên");
            itemStaff.addActionListener(e -> {
                new EmployeeManagementView(this, employeeManager);
            });

            // --- [ĐÃ SỬA] KẾT NỐI VÀ TỰ ĐỘNG REFRESH KHI ĐÓNG ---
            JMenuItem itemProduct = new JMenuItem("Quản lý Loại Bánh & Giá");
            itemProduct.addActionListener(e -> {
                ProductManagementView view = new ProductManagementView(inventoryService);
                // Lắng nghe sự kiện khi cửa sổ Quản lý đóng lại
                view.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        // Load lại dữ liệu mới nhất lên lưới bán hàng
                        loadProductsToGrid();
                    }
                });
            });
            // ----------------------------------------------------

            JMenuItem itemImport = new JMenuItem("Nhập Kho Nguyên Liệu");
            itemImport.addActionListener(e -> new IngredientManagementView(inventoryService));

            //JMenuItem itemProduce = new JMenuItem("Lập Lệnh Sản Xuất Bánh");
            //itemProduce.addActionListener(e -> showFeature("Sản Xuất"));

            menuMain.add(itemStaff);
            menuMain.addSeparator();
            menuMain.add(itemProduct);
            menuMain.add(itemImport);
            //menuMain.add(itemProduce);
            menuMain.addSeparator();
        }

        JMenuItem itemRevenue = new JMenuItem(isManager ? "Báo Cáo Doanh Thu" : "Xem Doanh Số Của Tôi");
        itemRevenue.addActionListener(e -> handleRevenueReport());
        menuMain.add(itemRevenue);

        //menuMain.addSeparator();
        //JMenuItem itemLogout = new JMenuItem("Đăng Xuất / Thoát");
        //itemLogout.addActionListener(e -> dispose());
        //menuMain.add(itemLogout);

        menuMain.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { menuMain.doClick(); }
        });

        // --- MENU TÀI KHOẢN (MỚI THÊM VÀO ĐỂ SỬA LỖI) ---
        JMenu menuAccount = new JMenu("  TÀI KHOẢN (" + currentUser.getUsername() + ")  ");
        styleMenu(menuAccount);

        JMenuItem itemChangePass = new JMenuItem("Đổi Mật Khẩu");
        itemChangePass.addActionListener(e -> {
            new ChangePasswordDialog(this, employeeManager, currentUser.getId());
        });

        JMenuItem itemLogoutAccount = new JMenuItem("Đăng Xuất");
        itemLogoutAccount.addActionListener(e -> dispose());

        menuAccount.add(itemChangePass);
        menuAccount.addSeparator();
        menuAccount.add(itemLogoutAccount);
        // ------------------------------------------------

        menuBar.add(menuMain);
        menuBar.add(menuAccount); // Đã có biến menuAccount bên trên, hết lỗi
        navbar.add(menuBar, BorderLayout.EAST);
        this.add(navbar, BorderLayout.NORTH);

        // =====================================================================
        // 2. GRID SẢN PHẨM (CENTER) - ĐÃ CĂN CHỈNH ĐẸP HƠN
        // =====================================================================
        productGridPanel = new JPanel();
        productGridPanel.setBackground(BG_COLOR);

        // GridLayout: 0 dòng (tự động), 4 cột, khoảng cách ngang 20, dọc 20
        productGridPanel.setLayout(new GridLayout(0, 4, 20, 20));
        productGridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(productGridPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20); // Cuộn mượt hơn
        scrollPane.setBorder(null);
        this.add(scrollPane, BorderLayout.CENTER);

        // =====================================================================
        // 3. BOTTOM PANEL
        // =====================================================================
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(new EmptyBorder(15, 30, 15, 30));
        bottomPanel.setPreferredSize(new Dimension(getWidth(), 80));

        lblCartStatus = new JLabel("Giỏ hàng: 0 sản phẩm");
        lblCartStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCartStatus.setForeground(Color.DARK_GRAY);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionPanel.setBackground(Color.WHITE);

        JButton btnReset = new JButton("Xóa Đơn Hàng");
        styleButton(btnReset, new Color(100, 100, 100), Color.WHITE);

        JButton btnProcess = new JButton("NHẬP (XUẤT HÓA ĐƠN)");
        styleButton(btnProcess, new Color(46, 204, 113), Color.WHITE);
        btnProcess.setPreferredSize(new Dimension(220, 45));

        actionPanel.add(btnReset);
        actionPanel.add(btnProcess);

        bottomPanel.add(lblCartStatus, BorderLayout.WEST);
        bottomPanel.add(actionPanel, BorderLayout.EAST);
        this.add(bottomPanel, BorderLayout.SOUTH);

        btnReset.addActionListener(e -> {
            if (shoppingCart.isEmpty()) return;
            if (JOptionPane.showConfirmDialog(this, "Xóa sạch giỏ hàng?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                resetCart();
            }
        });

        btnProcess.addActionListener(e -> {
            if (shoppingCart.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Giỏ hàng trống!");
                return;
            }
            // --- MỞ MÀN HÌNH CHECKOUT ---
            new CheckoutView(this, inventoryService, orderManager, currentUser, shoppingCart);
        });
    }

    // --- LOGIC ---
    private void loadProductsToGrid() {
        productGridPanel.removeAll();
        List<Product> products = inventoryService.getAllProducts();
        for (Product p : products) {
            productGridPanel.add(new ProductCard(p));
        }
        // Hack nhỏ để grid luôn đẹp nếu ít sản phẩm (tránh bị giãn to đùng)
        // Nếu ít hơn 4 sản phẩm, thêm các panel rỗng để giữ form
        int emptySlots = 4 - (products.size() % 4);
        if (emptySlots < 4 && emptySlots > 0) {
            for(int i=0; i<emptySlots; i++) {
                JPanel dummy = new JPanel();
                dummy.setOpaque(false);
                productGridPanel.add(dummy);
            }
        }

        productGridPanel.revalidate();
        productGridPanel.repaint();
    }

    private void addToCart(Product product, int quantity) {
        if (quantity <= 0) return;
        shoppingCart.put(product.getId(), shoppingCart.getOrDefault(product.getId(), 0) + quantity);
        updateCartStatus();
        JOptionPane.showMessageDialog(this, "Đã thêm " + quantity + " " + product.getName() + " vào đơn.");
    }

    private void resetCart() {
        shoppingCart.clear();
        updateCartStatus();
        loadProductsToGrid();
    }

    public void resetCartPublic() {
        resetCart(); // Gọi lại hàm private cũ
    }

    private void updateCartStatus() {
        int totalItems = shoppingCart.values().stream().mapToInt(Integer::intValue).sum();
        lblCartStatus.setText("Giỏ hàng: " + totalItems + " sản phẩm đang chờ thanh toán");
    }

    private void handleProcessOrder() {
        if (shoppingCart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống! Vui lòng chọn bánh.");
            return;
        }
        StringBuilder bill = new StringBuilder("=== XÁC NHẬN ĐƠN HÀNG ===\n\n");
        long totalMoney = 0;
        for (Map.Entry<String, Integer> entry : shoppingCart.entrySet()) {
            Product p = inventoryService.getProductById(entry.getKey());
            if (p != null) {
                long cost = (long) (p.getSellPrice() * entry.getValue());
                totalMoney += cost;
                bill.append(String.format("- %s (x%d): %,d VND\n", p.getName(), entry.getValue(), cost));
            }
        }
        bill.append("\n--------------------------------\n");
        bill.append(String.format("TỔNG TIỀN: %,d VND", totalMoney));

        if (JOptionPane.showConfirmDialog(this, bill.toString() + "\n\nXuất hóa đơn và trừ kho?", "Thanh Toán", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            // TODO: Gọi hàm trừ kho thật ở đây
            JOptionPane.showMessageDialog(this, "Thanh toán thành công! (Đã trừ kho ảo)");
            resetCart();
        }
    }

    private void styleMenu(JMenu menu) {
        menu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menu.setForeground(Color.WHITE);
        menu.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void showFeature(String name) {
        JOptionPane.showMessageDialog(this, "Tính năng [" + name + "] đang phát triển!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleRevenueReport() {
        //String[] opts = {"Toàn bộ cửa hàng", "Theo nhân viên"};
        new RevenueView(this, orderManager, employeeManager, currentUser);
        //int sel = JOptionPane.showOptionDialog(this, "Chọn loại báo cáo:", "Doanh Thu", 0, 3, null, opts, opts[0]);
        //if(sel == 0) JOptionPane.showMessageDialog(this, "Hiển thị doanh thu TOÀN BỘ...");
        //else if (sel == 1) JOptionPane.showMessageDialog(this, "Hiển thị danh sách nhân viên để chọn...");
    }
    /*
    private ImageIcon loadResizedImage(String path, int w, int h) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) return null;
            BufferedImage img = ImageIO.read(url);
            Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }

     */
    private ImageIcon loadResizedImage(String imagePath, int w, int h) {
        // imagePath ví dụ: "/cakeAvatar/CAKE_001.jpg"
        // trích xuất ID: "CAKE_001"
        try {
            BufferedImage img = null;

            // Lấy ID sản phẩm từ đường dẫn (Hơi thủ công nhưng giữ logic cũ của bạn)
            String fileName = imagePath.substring(imagePath.lastIndexOf("/") + 1); // CAKE_001.jpg

            // 1. Kiểm tra thư mục "images" bên ngoài trước
            File externalFile = new File("images/" + fileName);
            if (externalFile.exists()) {
                img = ImageIO.read(externalFile);
            }

            // 2. Nếu không có, tìm trong Resource bên trong file EXE
            if (img == null) {
                URL internalUrl = getClass().getResource(imagePath);
                if (internalUrl != null) {
                    img = ImageIO.read(internalUrl);
                }
            }

            // 3. Resize ảnh
            if (img != null) {
                Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception e) {
            // e.printStackTrace();
        }
        return null; // Trả về null để bên ngoài tự set ảnh default
    }

    private void styleButton(JButton btn, Color bg, Color text) {
        btn.setBackground(bg);
        btn.setForeground(text);
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // =========================================================================
    // INNER CLASS: PRODUCT CARD (THIẾT KẾ LẠI ĐẸP HƠN)
    // =========================================================================
    private class ProductCard extends JPanel {
        private final Product product;
        private JSpinner spinnerQuantity;

        public ProductCard(Product product) {
            this.product = product;
            initCard();
        }

        private void initCard() {
            // Set Layout dọc
            this.setLayout(new BorderLayout());
            this.setBackground(Color.WHITE);
            // Kích thước cố định để các ô đều nhau (Rộng 240, Cao 320)
            this.setPreferredSize(new Dimension(240, 320));
            this.putClientProperty(FlatClientProperties.STYLE, "arc: 20; border: 1,1,1,1, #e0e0e0");

            int currentStock = (product instanceof TangibleProduct) ? ((TangibleProduct) product).getTotalStock() : 999;

            // 1. ẢNH BÁNH (VUÔNG & TO)
            JLabel lblImage = new JLabel();
            lblImage.setHorizontalAlignment(SwingConstants.CENTER);
            String imgPath = "/cakeAvatar/" + product.getId() + ".jpg";
            // Resize ảnh thành hình vuông 180x180
            ImageIcon icon = loadResizedImage(imgPath, 180, 180);
            if (icon == null) icon = loadResizedImage("/cakeAvatar/default.png", 180, 180);
            if (icon != null) lblImage.setIcon(icon);
            else lblImage.setText("[NO IMAGE]");

            // Padding cho ảnh
            lblImage.setBorder(new EmptyBorder(15, 10, 5, 10));

            // 2. THÔNG TIN (CENTER)
            JPanel infoPanel = new JPanel();
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

            JLabel lblName = new JLabel(product.getName());
            lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblPrice = new JLabel(String.format("%,.0f đ", product.getSellPrice()));
            lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblPrice.setForeground(BRAND_COLOR);
            lblPrice.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblStock = new JLabel("Kho: " + currentStock);
            lblStock.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblStock.setForeground(Color.GRAY);
            lblStock.setAlignmentX(Component.CENTER_ALIGNMENT);

            infoPanel.add(lblName);
            infoPanel.add(Box.createVerticalStrut(3));
            infoPanel.add(lblPrice);
            infoPanel.add(Box.createVerticalStrut(3));
            infoPanel.add(lblStock);

            // 3. CONTROLS (BOTTOM)
            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
            controlPanel.setBackground(Color.WHITE);

            SpinnerModel model = new SpinnerNumberModel(0, 0, currentStock, 1);
            spinnerQuantity = new JSpinner(model);
            spinnerQuantity.setPreferredSize(new Dimension(60, 30));

            // Căn giữa số trong spinner
            JComponent editor = spinnerQuantity.getEditor();
            if (editor instanceof JSpinner.DefaultEditor) {
                ((JSpinner.DefaultEditor) editor).getTextField().setHorizontalAlignment(JTextField.CENTER);
            }

            JButton btnAdd = new JButton("Thêm");
            styleButton(btnAdd, new Color(52, 152, 219), Color.WHITE);
            btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnAdd.setPreferredSize(new Dimension(80, 30));

            btnAdd.addActionListener(e -> {
                int qty = (int) spinnerQuantity.getValue();
                if (qty > 0) {
                    addToCart(product, qty);
                    spinnerQuantity.setValue(0);
                } else {
                    JOptionPane.showMessageDialog(this, "Số lượng phải > 0");
                }
            });

            controlPanel.add(spinnerQuantity);
            controlPanel.add(btnAdd);

            this.add(lblImage, BorderLayout.NORTH);
            this.add(infoPanel, BorderLayout.CENTER);
            this.add(controlPanel, BorderLayout.SOUTH);
        }
    }
}