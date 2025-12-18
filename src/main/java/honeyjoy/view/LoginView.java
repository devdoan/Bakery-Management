package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.employee.Employee;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.InventoryService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.awt.Insets;

public class LoginView extends JFrame {

    // --- CẤU HÌNH MÀU SẮC & FONT ---
    private static final Color BRAND_COLOR = Color.decode("#d72638"); // Màu đỏ chủ đạo
    private static final Color HOVER_COLOR = Color.decode("#a81b2b"); // Màu đỏ đậm khi di chuột
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 14);

    // --- SERVICES ---
    private final EmployeeManager employeeManager;
    private final InventoryService inventoryService;

    // --- COMPONENTS ---
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginView(EmployeeManager empMgr, InventoryService invService) {
        this.employeeManager = empMgr;
        this.inventoryService = invService;

        initFrame();
        initComponents();
        addEvents();

        this.setVisible(true);
    }

    private void initFrame() {
        setTitle("HoneyJoy Bakery");
        setSize(1000, 600); // Kích thước rộng chuẩn HD
        setLocationRelativeTo(null); // Căn giữa màn hình
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Sử dụng GridBagLayout để chia tỷ lệ màn hình chính xác
        setLayout(new GridBagLayout());
    }

    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; // Kéo giãn full chiều cao

        // =====================================================================
        // PHẦN 1: PANEL TRÁI (BACKGROUND ĐỎ - CHIẾM 1/3)
        // =====================================================================
        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(BRAND_COLOR);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS)); // Xếp dọc

        // -- Tạo một Panel con ở trong để căn giữa nội dung logo --
        JPanel leftContent = new JPanel();
        leftContent.setOpaque(false); // Trong suốt để lấy màu nền đỏ
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));

        // 1. Logo
        JLabel lblLogo = new JLabel();
        ImageIcon icon = loadResizedImage("/honeyjoy-logo.jpg", 180, 180); // Load ảnh từ resource
        if (icon != null) {
            lblLogo.setIcon(icon);
        } else {
            lblLogo.setText("[LOGO]");
            lblLogo.setForeground(Color.WHITE);
        }
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Dòng chữ Slogan
        JLabel lblSlogan = new JLabel("Bakery Management System");
        lblSlogan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblSlogan.setForeground(TEXT_COLOR);
        lblSlogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add vào Left Content
        leftContent.add(lblLogo);
        leftContent.add(Box.createVerticalStrut(20)); // Khoảng cách Logo và chữ
        leftContent.add(lblSlogan);

        // Add Content vào Panel Trái (Dùng GridBag để căn giữa tuyệt đối theo chiều dọc)
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.add(leftContent);

        // --- ADD PANEL TRÁI VÀO FRAME ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.35; // Chiếm 35% chiều ngang (khoảng 1/3)
        gbc.weighty = 1.0;
        add(leftPanel, gbc);


        // =====================================================================
        // PHẦN 2: PANEL PHẢI (MÀU TRẮNG - CHIẾM 2/3)
        // =====================================================================
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new GridBagLayout()); // Căn giữa form đăng nhập

        // -- Container chứa Form --
        JPanel formContainer = new JPanel();
        formContainer.setBackground(Color.WHITE);
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Tiêu đề form (Optional - để cho đẹp)
        JLabel lblLoginTitle = new JLabel("ĐĂNG NHẬP");
        lblLoginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLoginTitle.setForeground(BRAND_COLOR);
        lblLoginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 2. Username Field
        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(FONT_PLAIN);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa label
        // Để căn lề trái cho label đẹp hơn thì cần bọc trong panel, nhưng ở đây căn giữa theo yêu cầu

        txtUsername = new JTextField();
        styleTextField(txtUsername, "Tên đăng nhập");

        // 3. Password Field
        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(FONT_PLAIN);
        lblPass.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtPassword = new JPasswordField();
        styleTextField(txtPassword, "Mật khẩu");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true; arc: 10;");
        txtPassword.setMargin(new Insets(5, 10, 5, 10));

        // 4. Button Login
        btnLogin = new JButton("Đăng nhập");
        btnLogin.setFont(FONT_BOLD);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(BRAND_COLOR);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setFocusPainted(false);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT); // Căn giữa nút
        // Kích thước nút
        btnLogin.setMaximumSize(new Dimension(200, 45));
        btnLogin.setPreferredSize(new Dimension(200, 45));
        // Bo tròn nút
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 20; borderWidth: 0;");

        // -- LẮP RÁP FORM --
        formContainer.add(lblLoginTitle);
        formContainer.add(Box.createVerticalStrut(40)); // Cách lề trên

        formContainer.add(txtUsername);
        formContainer.add(Box.createVerticalStrut(20)); // Khoảng cách 2 ô

        formContainer.add(txtPassword);
        formContainer.add(Box.createVerticalStrut(30)); // Khoảng cách nút và ô nhập

        formContainer.add(btnLogin);

        // Add form vào Panel Phải
        rightPanel.add(formContainer);

        // --- ADD PANEL PHẢI VÀO FRAME ---
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.65; // Chiếm 65% chiều ngang (khoảng 2/3)
        add(rightPanel, gbc);
    }

    // --- HÀM STYLE CHO Ô NHẬP LIỆU ---
    private void styleTextField(JTextField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setMaximumSize(new Dimension(350, 45)); // Chiều rộng cố định 350px
        field.setPreferredSize(new Dimension(350, 45));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        // Style FlatLaf
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 1; borderColor: #cccccc");
        field.setMargin(new Insets(5, 10, 5, 10));
    }

    // --- SỰ KIỆN (EVENTS) ---
    private void addEvents() {
        // Sự kiện click nút Login
        btnLogin.addActionListener(e -> handleLogin());

        // Sự kiện Enter ở ô Password cũng Login
        txtPassword.addActionListener(e -> handleLogin());

        // Hiệu ứng Hover màu Đậm/Nhạt cho nút Login
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnLogin.setBackground(HOVER_COLOR); // Đậm hơn khi chuột vào
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnLogin.setBackground(BRAND_COLOR); // Trở về màu gốc khi chuột ra
            }
        });
    }

    // --- LOGIC XỬ LÝ ĐĂNG NHẬP ---
    private void handleLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Username và Password!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Employee emp = employeeManager.login(user, pass);

        if (emp != null) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công!\nXin chào: " + emp.getName());
            this.dispose(); // Đóng màn hình login

            // --- MỞ MÀN HÌNH BÁN HÀNG ---
            // Lưu ý: InventoryService đã có sẵn từ lúc truyền vào LoginView
            new SalesView(emp, employeeManager, inventoryService);
        } else {
            JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- HÀM TIỆN ÍCH LOAD ẢNH ---
    private ImageIcon loadResizedImage(String path, int width, int height) {
        try {
            URL url = getClass().getResource(path);
            if (url == null) return null;
            BufferedImage img = ImageIO.read(url);
            Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}