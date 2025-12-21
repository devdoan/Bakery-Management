package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Manager;
import honeyjoy.model.note.StickyNote;
import honeyjoy.model.products.Product;
import honeyjoy.model.products.TangibleProduct;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.InventoryService;
import honeyjoy.service.NoteService;
import honeyjoy.service.OrderManager;
import honeyjoy.view.component.StickyNoteWidget;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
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
    private final OrderManager orderManager;

    // [NEW] Service cho Note
    private final NoteService noteService;

    // Giỏ hàng
    private final Map<String, Integer> shoppingCart = new HashMap<>();

    // --- COMPONENTS ---
    // [NEW] LayeredPane để chứa Note nổi lên trên
    private JLayeredPane layeredPane;
    // [NEW] Panel chứa toàn bộ giao diện bán hàng cũ (nằm lớp dưới)
    private JPanel mainContentPanel;

    private JPanel productGridPanel;
    private JLabel lblCartStatus;

    public SalesView(Employee user, EmployeeManager empMgr, InventoryService invService) {
        this.currentUser = user;
        this.employeeManager = empMgr;
        this.inventoryService = invService;
        this.orderManager = new OrderManager(invService);

        // Khởi tạo Note Service
        this.noteService = new NoteService();

        initFrame();
        initComponents();
        loadProductsToGrid();

        // [NEW] Load các note lên màn hình
        loadStickyNotes();

        this.setVisible(true);
    }

    private void initFrame() {
        setTitle("HoneyJoy POS - " + currentUser.getName());
        setSize(1300, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // --- CẤU HÌNH LAYERED PANE ---
        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(1300, 850));
        this.setContentPane(layeredPane); // Set content pane là LayeredPane

        // Tạo panel chứa giao diện chính (Background Layout)
        mainContentPanel = new JPanel(new BorderLayout());

        // Add vào lớp dưới cùng (Default Layer)
        layeredPane.add(mainContentPanel, JLayeredPane.DEFAULT_LAYER);

        // Sự kiện Resize: Đảm bảo giao diện chính luôn full màn hình
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // Lấy kích thước thực tế của vùng hiển thị (đã trừ thanh tiêu đề)
                int w = getContentPane().getWidth();
                int h = getContentPane().getHeight();

                // Ép mainContentPanel phủ kín vùng này
                mainContentPanel.setBounds(0, 0, w, h);
                mainContentPanel.revalidate();
            }
        });
    }

    private void initComponents() {
        // =====================================================================
        // NAVBAR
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
        //lblAvatar.putClientProperty(FlatClientProperties.STYLE, "arc: 999");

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

            JMenuItem itemProduct = new JMenuItem("Quản lý Loại Bánh & Giá");
            itemProduct.addActionListener(e -> {
                ProductManagementView view = new ProductManagementView(inventoryService);
                view.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        loadProductsToGrid();
                    }
                });
            });

            JMenuItem itemImport = new JMenuItem("Nhập Kho Nguyên Liệu");
            itemImport.addActionListener(e -> new IngredientManagementView(inventoryService));

            menuMain.add(itemStaff);
            menuMain.addSeparator();
            menuMain.add(itemProduct);
            menuMain.add(itemImport);
            menuMain.addSeparator();
        }

        // [NEW] ITEM MENU STICKY NOTE
        JMenuItem itemNote = new JMenuItem("Gửi tin nhắn / Sticky Note");
        itemNote.setIcon(UIManager.getIcon("FileView.fileIcon")); // Icon mặc định (có thể thay)
        itemNote.addActionListener(e -> {
            new NoteManagerDialog(this, noteService, employeeManager, currentUser);
            // Sau khi đóng dialog, reload lại note để cập nhật nếu có gửi cho chính mình
            loadStickyNotes();
        });
        menuMain.add(itemNote);
        menuMain.addSeparator();

        JMenuItem itemRevenue = new JMenuItem(isManager ? "Báo Cáo Doanh Thu" : "Xem Doanh Số Của Tôi");
        itemRevenue.addActionListener(e -> handleRevenueReport());
        menuMain.add(itemRevenue);

        menuMain.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { menuMain.doClick(); }
        });

        // --- MENU TÀI KHOẢN ---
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

        menuBar.add(menuMain);
        menuBar.add(menuAccount);
        navbar.add(menuBar, BorderLayout.EAST);

        // [MODIFIED] Add vào mainContentPanel thay vì this
        mainContentPanel.add(navbar, BorderLayout.NORTH);

        // =====================================================================
        // 2. GRID SẢN PHẨM (CENTER)
        // =====================================================================
        productGridPanel = new JPanel();
        productGridPanel.setBackground(BG_COLOR);
        productGridPanel.setLayout(new GridLayout(0, 4, 20, 20));
        productGridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(productGridPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(null);

        // [MODIFIED] Add vào mainContentPanel
        mainContentPanel.add(scrollPane, BorderLayout.CENTER);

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

        // [MODIFIED] Add vào mainContentPanel
        mainContentPanel.add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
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
            new CheckoutView(this, inventoryService, orderManager, currentUser, shoppingCart);
        });
    }

    // --- [NEW] LOAD STICKY NOTES ---
    public void loadStickyNotes() {
        // Xóa các note cũ trên UI (nếu có) để vẽ lại, tránh trùng lặp
        for (Component comp : layeredPane.getComponentsInLayer(JLayeredPane.PALETTE_LAYER)) {
            if (comp instanceof StickyNoteWidget) {
                layeredPane.remove(comp);
            }
        }

        // Lấy danh sách note dành cho user hiện tại
        List<StickyNote> myNotes = noteService.getActiveNotesForUser(currentUser.getId());

        for (StickyNote note : myNotes) {
            StickyNoteWidget widget = new StickyNoteWidget(note, currentUser.getId(), noteService, layeredPane);
            // Add vào lớp PALETTE (cao hơn lớp Default chứa giao diện chính)
            layeredPane.add(widget, JLayeredPane.PALETTE_LAYER);
        }

        layeredPane.revalidate();
        layeredPane.repaint();
    }

    private void loadProductsToGrid() {
        productGridPanel.removeAll();
        List<Product> products = inventoryService.getAllProducts();
        for (Product p : products) {
            productGridPanel.add(new ProductCard(p));
        }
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
        resetCart();
    }

    private void updateCartStatus() {
        int totalItems = shoppingCart.values().stream().mapToInt(Integer::intValue).sum();
        lblCartStatus.setText("Giỏ hàng: " + totalItems + " sản phẩm đang chờ thanh toán");
    }

    private void styleMenu(JMenu menu) {
        menu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menu.setForeground(Color.WHITE);
        menu.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void handleRevenueReport() {
        new RevenueView(this, orderManager, employeeManager, currentUser);
    }

    private ImageIcon loadResizedImage(String imagePath, int w, int h) {
        try {
            BufferedImage img = null;
            String fileName = imagePath.substring(imagePath.lastIndexOf("/") + 1);

            // Kiểm tra thư mục "images" bên ngoài trước
            File externalFile = new File("images/" + fileName);
            if (externalFile.exists()) {
                img = ImageIO.read(externalFile);
            }

            // Nếu không có, tìm trong Resource bên trong file EXE
            if (img == null) {
                URL internalUrl = getClass().getResource(imagePath);
                if (internalUrl != null) {
                    img = ImageIO.read(internalUrl);
                }
            }

            if (img != null) {
                Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception e) {
            // e.printStackTrace();
        }
        return null;
    }

    private void styleButton(JButton btn, Color bg, Color text) {
        btn.setBackground(bg);
        btn.setForeground(text);
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // =========================================================================
    // INNER CLASS: PRODUCT CARD
    // =========================================================================
    private class ProductCard extends JPanel {
        private final Product product;
        private JSpinner spinnerQuantity;

        public ProductCard(Product product) {
            this.product = product;
            initCard();
        }

        private void initCard() {
            this.setLayout(new BorderLayout());
            this.setBackground(Color.WHITE);
            this.setPreferredSize(new Dimension(240, 320));
            this.putClientProperty(FlatClientProperties.STYLE, "arc: 20; border: 1,1,1,1, #e0e0e0");

            int currentStock = (product instanceof TangibleProduct) ? ((TangibleProduct) product).getTotalStock() : 999;

            JLabel lblImage = new JLabel();
            lblImage.setHorizontalAlignment(SwingConstants.CENTER);
            String imgPath = "/cakeAvatar/" + product.getId() + ".jpg";
            ImageIcon icon = loadResizedImage(imgPath, 180, 180);
            if (icon == null) icon = loadResizedImage("/cakeAvatar/default.png", 180, 180);
            if (icon != null) lblImage.setIcon(icon);
            else lblImage.setText("[NO IMAGE]");
            lblImage.setBorder(new EmptyBorder(15, 10, 5, 10));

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

            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
            controlPanel.setBackground(Color.WHITE);

            SpinnerModel model = new SpinnerNumberModel(0, 0, currentStock, 1);
            spinnerQuantity = new JSpinner(model);
            spinnerQuantity.setPreferredSize(new Dimension(60, 30));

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