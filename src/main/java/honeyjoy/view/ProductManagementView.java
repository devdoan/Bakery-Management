package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.inventory.Batch;
import honeyjoy.model.inventory.Ingredient;
import honeyjoy.model.products.Cake;
import honeyjoy.model.products.Product;
import honeyjoy.model.products.TangibleProduct;
import honeyjoy.service.InventoryService;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ProductManagementView extends JFrame {

    private final InventoryService inventoryService;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    private File selectedImageFile = null;
    private JLabel lblImagePreview;

    private static final Color BRAND_COLOR = Color.decode("#d72638");

    public ProductManagementView(InventoryService invService) {
        this.inventoryService = invService;
        initFrame();
        initComponents();
        loadDataToTable();
        setVisible(true);
    }

    private void initFrame() {
        setTitle("Quản Lý Danh Mục Bánh & Kho Thành Phẩm");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void initComponents() {
        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BRAND_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("DANH SÁCH BÁNH & CÔNG THỨC");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm kiếm bánh...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 15; margin: 0,10,0,10");
        txtSearch.setPreferredSize(new Dimension(300, 35));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable(txtSearch.getText());
            }
        });

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(txtSearch, BorderLayout.EAST);
        this.add(headerPanel, BorderLayout.NORTH);

        // --- TABLE ---
        String[] columnNames = {"Mã SP", "Tên Bánh", "Hương Vị", "Size", "Tồn Kho", "Giá Bán (VND)"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        this.add(new JScrollPane(table), BorderLayout.CENTER);

        // --- TOOLBAR ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        bottomPanel.setBackground(Color.WHITE);

        JButton btnAdd = new JButton("Tạo Bánh Mới");
        styleButton(btnAdd, new Color(46, 204, 113));

        JButton btnEdit = new JButton("Sửa Thông Tin / Công Thức");
        styleButton(btnEdit, new Color(52, 152, 219));

        JButton btnProduce = new JButton("Sản Xuất (Trừ NL -> Thêm Bánh)");
        styleButton(btnProduce, new Color(243, 156, 18));

        JButton btnManageBatch = new JButton("Chi Tiết Lô / Điều Chỉnh");
        styleButton(btnManageBatch, Color.DARK_GRAY);

        JButton btnDelete = new JButton("Xóa Bánh");
        styleButton(btnDelete, new Color(231, 76, 60));

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(btnProduce);
        bottomPanel.add(btnManageBatch);
        bottomPanel.add(btnDelete);

        this.add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
        btnAdd.addActionListener(e -> showProductEditor(null));

        btnEdit.addActionListener(e -> {
            Product p = getSelectedProduct();
            if (p != null) showProductEditor(p);
        });

        btnProduce.addActionListener(e -> {
            Product p = getSelectedProduct();
            if (p != null) showProductionDialog(p);
        });

        btnManageBatch.addActionListener(e -> {
            Product p = getSelectedProduct();
            if (p != null && p instanceof TangibleProduct) {
                showBatchManagementDialog((TangibleProduct) p);
            }
        });

        btnDelete.addActionListener(e -> handleDelete());
    }

    // =========================================================================
    // DIALOG 1: EDITOR
    // =========================================================================
    private void showProductEditor(Product productToEdit) {
        JDialog dialog = new JDialog(this, (productToEdit == null) ? "Tạo Bánh Mới" : "Sửa Thông Tin Bánh", true);
        dialog.setSize(1000, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        selectedImageFile = null;

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Image
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBorder(BorderFactory.createTitledBorder("Hình Ảnh Sản Phẩm"));
        imagePanel.setPreferredSize(new Dimension(200, 200));
        lblImagePreview = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
        lblImagePreview.setBackground(Color.LIGHT_GRAY);
        lblImagePreview.setOpaque(true);
        JButton btnChooseImage = new JButton("Chọn Ảnh...");
        btnChooseImage.addActionListener(e -> chooseImage(dialog));
        imagePanel.add(lblImagePreview, BorderLayout.CENTER);
        imagePanel.add(btnChooseImage, BorderLayout.SOUTH);

        if (productToEdit != null) updateImagePreview("/cakeAvatar/" + productToEdit.getId() + ".jpg");

        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Thông Tin Chi Tiết"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtFlavor = new JTextField();
        JComboBox<String> cboSize = new JComboBox<>(new String[]{"Nhỏ", "Vừa", "Lớn", "Đặc Biệt"});
        JTextField txtSellPrice = new JTextField();

        if (productToEdit != null) {
            txtId.setText(productToEdit.getId());
            txtId.setEditable(false);
            txtName.setText(productToEdit.getName());
            txtSellPrice.setText(String.format("%.0f", productToEdit.getSellPrice())); // Hiển thị giá không có số thập phân thừa
            if (productToEdit instanceof Cake) {
                txtFlavor.setText(((Cake) productToEdit).getFlavor());
                cboSize.setSelectedItem(((Cake) productToEdit).getSize());
            }
        }

        int row = 0;
        addFormRow(formPanel, "Mã Bánh (ID):", txtId, gbc, row++);
        addFormRow(formPanel, "Tên Bánh:", txtName, gbc, row++);
        addFormRow(formPanel, "Hương Vị:", txtFlavor, gbc, row++);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; formPanel.add(new JLabel("Kích Thước:"), gbc);
        gbc.gridx = 1; formPanel.add(cboSize, gbc); row++;
        addFormRow(formPanel, "Giá Bán (VND):", txtSellPrice, gbc, row++);

        JPanel infoContainer = new JPanel(new BorderLayout(10, 10));
        infoContainer.add(imagePanel, BorderLayout.NORTH);
        infoContainer.add(formPanel, BorderLayout.CENTER);
        leftPanel.add(infoContainer, BorderLayout.CENTER);

        // Recipe
        JPanel recipeContainer = new JPanel();
        recipeContainer.setLayout(new BoxLayout(recipeContainer, BoxLayout.Y_AXIS));

        if (productToEdit != null) {
            for (Map.Entry<String, Double> entry : productToEdit.getRecipe().entrySet()) {
                addRecipeRow(recipeContainer, entry.getKey(), entry.getValue());
            }
        } else {
            addRecipeRow(recipeContainer, null, 0);
        }

        JScrollPane scrollRecipe = new JScrollPane(recipeContainer);
        scrollRecipe.setBorder(BorderFactory.createTitledBorder("Công Thức (Nguyên liệu trừ kho)"));
        JButton btnAddIngredient = new JButton("+ Thêm Thành Phần");
        btnAddIngredient.addActionListener(e -> {
            addRecipeRow(recipeContainer, null, 0);
            recipeContainer.revalidate();
        });

        JPanel recipePanel = new JPanel(new BorderLayout());
        recipePanel.add(scrollRecipe, BorderLayout.CENTER);
        recipePanel.add(btnAddIngredient, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, recipePanel);
        splitPane.setDividerLocation(500);
        dialog.add(splitPane, BorderLayout.CENTER);

        JButton btnSave = new JButton("LƯU SẢN PHẨM");
        styleButton(btnSave, BRAND_COLOR);
        btnSave.setPreferredSize(new Dimension(200, 50));

        // --- XỬ LÝ LƯU ---
        btnSave.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Thiếu Mã hoặc Tên bánh!");
                    return;
                }

                double baseP = 0; // Giá vốn mặc định 0
                double sellP = 0;

                try {
                    sellP = Double.parseDouble(txtSellPrice.getText());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Giá bán phải là số hợp lệ!");
                    return;
                }

                //if (selectedImageFile != null) saveImageToResources(selectedImageFile, txtId.getText());
                if (selectedImageFile != null) saveImageToExternal(selectedImageFile, txtId.getText());

                Cake cake;
                if (productToEdit == null) {
                    // --- THÊM MỚI ---
                    if (inventoryService.getProductById(txtId.getText()) != null) {
                        JOptionPane.showMessageDialog(dialog, "Mã ID đã tồn tại!");
                        return;
                    }
                    cake = new Cake(txtId.getText(), txtName.getText(), baseP, txtFlavor.getText(), cboSize.getSelectedItem().toString());

                    // [QUAN TRỌNG] Gán giá bán từ ô nhập vào đối tượng mới tạo
                    cake.setSellPrice(sellP);

                    inventoryService.addNewProduct(cake);
                } else {
                    // --- CẬP NHẬT ---
                    cake = (Cake) productToEdit;
                    cake.setName(txtName.getText()); // Cập nhật tên nếu có sửa
                    cake.setSellPrice(sellP);
                }

                // Cập nhật công thức
                cake.getRecipe().clear();
                for (Component comp : recipeContainer.getComponents()) {
                    if (comp instanceof JPanel) {
                        JPanel rowPanel = (JPanel) comp;
                        JComboBox box = (JComboBox) rowPanel.getComponent(0);
                        JSpinner spin = (JSpinner) rowPanel.getComponent(1);
                        Ingredient selectedIng = (Ingredient) box.getSelectedItem();
                        double amount = (double) spin.getValue();
                        if (selectedIng != null && amount > 0) {
                            cake.addRecipeIngredient(selectedIng.getId(), amount);
                        }
                    }
                }
                inventoryService.updateProduct(cake);
                loadDataToTable();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Lưu thành công!");

            } catch (Exception ex) { ex.printStackTrace(); }
        });

        dialog.add(btnSave, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void addRecipeRow(JPanel container, String ingId, double amount) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        row.setBorder(new EmptyBorder(5, 0, 5, 0));
        List<Ingredient> ingredients = inventoryService.getAllIngredients();

        JComboBox<Ingredient> cboIng = new JComboBox<>(ingredients.toArray(new Ingredient[0]));
        cboIng.setPreferredSize(new Dimension(200, 30));
        cboIng.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Ingredient) setText(((Ingredient) value).getName());
                return this;
            }
        });

        JSpinner spinner = new JSpinner(new SpinnerNumberModel(amount, 0.0, 10000.0, 0.01));
        spinner.setPreferredSize(new Dimension(80, 30));

        JLabel lblUnit = new JLabel("...");
        lblUnit.setPreferredSize(new Dimension(40, 30));
        lblUnit.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        cboIng.addActionListener(e -> {
            Ingredient i = (Ingredient) cboIng.getSelectedItem();
            if (i != null) lblUnit.setText(i.getUnit());
        });

        if (ingId != null) {
            for (Ingredient i : ingredients) {
                if (i.getId().equals(ingId)) {
                    cboIng.setSelectedItem(i);
                    lblUnit.setText(i.getUnit());
                    break;
                }
            }
        } else if (ingredients.size() > 0) {
            cboIng.setSelectedIndex(0);
            lblUnit.setText(ingredients.get(0).getUnit());
        }

        JButton btnRemove = new JButton("X");
        btnRemove.setForeground(Color.RED);
        btnRemove.setMargin(new Insets(2, 5, 2, 5));
        btnRemove.addActionListener(e -> {
            container.remove(row);
            container.revalidate();
            container.repaint();
        });

        row.add(cboIng);
        row.add(spinner);
        row.add(lblUnit);
        row.add(btnRemove);
        container.add(row);
    }

    // --- CÁC HÀM CÒN LẠI GIỮ NGUYÊN ---

    private void loadDataToTable() {
        tableModel.setRowCount(0);
        List<Product> products = inventoryService.getAllProducts();
        for (Product p : products) {
            String flavor = "-", size = "-";
            int stock = 0;
            if (p instanceof Cake) {
                Cake c = (Cake) p;
                flavor = c.getFlavor();
                size = c.getSize();
            }
            if (p instanceof TangibleProduct) stock = ((TangibleProduct) p).getTotalStock();
            tableModel.addRow(new Object[]{p.getId(), p.getName(), flavor, size, stock, String.format("%,.0f", p.getSellPrice())});
        }
    }

    private Product getSelectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Vui lòng chọn bánh!"); return null; }
        return inventoryService.getProductById((String) table.getValueAt(row, 0));
    }

    private void filterTable(String query) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        if (query.trim().isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
    }

    private void handleDelete() {
        Product p = getSelectedProduct();
        if (p != null && JOptionPane.showConfirmDialog(this, "Xóa bánh này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            inventoryService.deleteProduct(p.getId());
            loadDataToTable();
        }
    }

    private void showProductionDialog(Product p) {
        JDialog dialog = new JDialog(this, "Sản Xuất: " + p.getName(), true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 1, 10, 10));

        JLabel lblInfo = new JLabel("<html><b>Quy Trình Sản Xuất:</b><br>1. Trừ nguyên liệu trong kho.<br>2. Tạo lô bánh mới (Batch).</html>", SwingConstants.CENTER);

        JPanel pnlQty = new JPanel();
        pnlQty.add(new JLabel("Số lượng sản xuất: "));
        JSpinner spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
        pnlQty.add(spinQty);

        JPanel pnlShelf = new JPanel();
        pnlShelf.add(new JLabel("Hạn sử dụng (Ngày): "));
        JSpinner spinShelf = new JSpinner(new SpinnerNumberModel(3, 1, 365, 1));
        pnlShelf.add(spinShelf);

        JButton btnConfirm = new JButton("XÁC NHẬN SẢN XUẤT");
        styleButton(btnConfirm, new Color(243, 156, 18));

        btnConfirm.addActionListener(e -> {
            int qty = (int) spinQty.getValue();
            int days = (int) spinShelf.getValue();
            try {
                if (inventoryService.canMakeProduct(p, qty)) {
                    inventoryService.produceProduct(p, qty, days);
                    JOptionPane.showMessageDialog(dialog, "Sản xuất thành công!\nĐã trừ nguyên liệu và cộng " + qty + " bánh vào kho.");
                    loadDataToTable();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Không đủ nguyên liệu trong kho!", "Lỗi Nguyên Liệu", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi: " + ex.getMessage());
            }
        });

        dialog.add(lblInfo);
        dialog.add(pnlQty);
        dialog.add(pnlShelf);
        dialog.add(new JLabel(""));
        dialog.add(btnConfirm);
        dialog.setVisible(true);
    }

    private void showBatchManagementDialog(TangibleProduct product) {
        JDialog dialog = new JDialog(this, "Chi Tiết Lô Bánh: " + product.getName(), true);
        dialog.setSize(900, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        String[] columns = {"Mã Lô", "Ngày SX", "Hết Hạn", "SL Ban Đầu", "SL Hiện Tại"};
        DefaultTableModel batchModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable batchTable = new JTable(batchModel);
        batchTable.setRowHeight(30);
        batchTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        batchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        updateBatchTable(batchModel, product);
        dialog.add(new JScrollPane(batchTable), BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDeleteBatch = new JButton("Xóa Lô Này");
        styleButton(btnDeleteBatch, new Color(192, 57, 43));
        JButton btnEditDate = new JButton("Sửa Hạn Sử Dụng");
        styleButton(btnEditDate, new Color(142, 68, 173));
        JButton btnAdjust = new JButton("Điều Chỉnh Kho (+/-)");
        styleButton(btnAdjust, new Color(41, 128, 185));

        pnlActions.add(btnDeleteBatch);
        pnlActions.add(btnEditDate);
        pnlActions.add(btnAdjust);
        dialog.add(pnlActions, BorderLayout.SOUTH);

        btnDeleteBatch.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn lô cần xóa!");
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(dialog, "Xóa vĩnh viễn lô [" + batchCode + "]?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                inventoryService.removeProductBatch(product.getId(), batchCode);
                updateBatchTable(batchModel, product);
                loadDataToTable();
                JOptionPane.showMessageDialog(dialog, "Đã xóa lô!");
            }
        });

        btnEditDate.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn lô cần sửa HSD!");
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);
            Object oldDateObj = batchTable.getValueAt(row, 2);
            String oldDateStr = oldDateObj.toString();
            DateTimeFormatter vnFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            String input = JOptionPane.showInputDialog(dialog,
                    "Nhập hạn sử dụng mới (dd/MM/yyyy):",
                    LocalDate.parse(oldDateStr).format(vnFormatter));

            if (input != null && !input.isEmpty()) {
                try {
                    LocalDate newDate = LocalDate.parse(input, vnFormatter);
                    inventoryService.updateProductBatchExpiry(product.getId(), batchCode, newDate);
                    updateBatchTable(batchModel, product);
                    JOptionPane.showMessageDialog(dialog, "Đã cập nhật HSD!");
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Ngày không hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnAdjust.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng CHỌN LÔ cần điều chỉnh!");
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);
            String currentQtyStr = batchTable.getValueAt(row, 4).toString();

            String msg = "Điều chỉnh lô: " + batchCode + "\nSL Hiện tại: " + currentQtyStr + "\n\nNhập số (+/-) để điều chỉnh:";
            String input = JOptionPane.showInputDialog(dialog, msg);

            if (input != null && !input.isEmpty()) {
                try {
                    int amount = Integer.parseInt(input);
                    if (amount == 0) return;
                    inventoryService.adjustProductBatchQuantity(product.getId(), batchCode, amount);
                    updateBatchTable(batchModel, product);
                    loadDataToTable();
                    JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng nhập số nguyên hợp lệ!");
                }
            }
        });

        dialog.setVisible(true);
    }

    private void updateBatchTable(DefaultTableModel model, TangibleProduct product) {
        model.setRowCount(0);
        List<Batch> batches = product.getBatches();
        for (Batch b : batches) {
            model.addRow(new Object[]{b.getBatchCode(), b.getMfgDate(), b.getExpDate(), b.getInitialQty(), b.getCurrentQty()});
        }
    }

    private void addFormRow(JPanel panel, String label, JTextField field, GridBagConstraints gbc, int row) {
        gbc.gridwidth = 1; gbc.gridx = 0; gbc.gridy = row; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; field.setPreferredSize(new Dimension(200, 30)); panel.add(field, gbc);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
    }

    private void chooseImage(JDialog parent) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Ảnh", "jpg", "png"));
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = chooser.getSelectedFile();
            try {
                BufferedImage img = ImageIO.read(selectedImageFile);
                lblImagePreview.setIcon(new ImageIcon(img.getScaledInstance(180, 180, Image.SCALE_SMOOTH)));
                lblImagePreview.setText("");
            } catch (IOException e) { e.printStackTrace(); }
        }
    }
    /*
    private void updateImagePreview(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url != null) {
                BufferedImage img = ImageIO.read(url);
                lblImagePreview.setIcon(new ImageIcon(img.getScaledInstance(180, 180, Image.SCALE_SMOOTH)));
                lblImagePreview.setText("");
            } else { lblImagePreview.setIcon(null); lblImagePreview.setText("Chưa có ảnh"); }
        } catch (Exception e) { lblImagePreview.setIcon(null); }
    } */
    // 1. HÀM HIỂN THỊ ẢNH (Ưu tiên ảnh bên ngoài -> sau đó đến ảnh mặc định bên trong)
    private void updateImagePreview(String productId) {
        try {
            BufferedImage img = null;

            // BƯỚC 1: Tìm ảnh ở thư mục "images" bên ngoài file EXE
            File externalFile = new File("images/" + productId + ".jpg");
            if (externalFile.exists()) {
                img = ImageIO.read(externalFile);
            }

            // BƯỚC 2: Nếu bên ngoài không có, tìm trong Resources (Ảnh mặc định đóng gói theo app)
            if (img == null) {
                URL internalUrl = getClass().getResource("/cakeAvatar/" + productId + ".jpg");
                if (internalUrl != null) {
                    img = ImageIO.read(internalUrl);
                }
            }

            // BƯỚC 3: Nếu vẫn không có, dùng ảnh mặc định
            if (img == null) {
                URL defaultUrl = getClass().getResource("/cakeAvatar/default.png");
                if (defaultUrl != null) img = ImageIO.read(defaultUrl);
            }

            // Hiển thị
            if (img != null) {
                lblImagePreview.setIcon(new ImageIcon(img.getScaledInstance(180, 180, Image.SCALE_SMOOTH)));
                lblImagePreview.setText("");
            } else {
                lblImagePreview.setIcon(null);
                lblImagePreview.setText("Không có ảnh");
            }
        } catch (Exception e) {
            e.printStackTrace();
            lblImagePreview.setIcon(null);
        }
    }

    /*
    // 2. HÀM LƯU ẢNH (Lưu ra thư mục "images" bên cạnh file EXE)
    private void saveImageToExternal(File srcFile, String productId) {
        try {
            // Tạo thư mục images nếu chưa có
            File dir = new File("images");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Copy file ảnh vào đó (đè lên nếu đã có)
            File destFile = new File(dir, productId + ".jpg");
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Đã lưu ảnh tại: " + destFile.getAbsolutePath());

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu ảnh: " + e.getMessage());
            e.printStackTrace();
        }
    }

     */
    // 2. HÀM LƯU ẢNH (Lưu ra thư mục "images" bên cạnh file EXE)
    private void saveImageToExternal(File srcFile, String productId) {
        try {
            // Tạo thư mục images nếu chưa có
            File dir = new File("images");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Copy file ảnh vào đó (đè lên nếu đã có)
            File destFile = new File(dir, productId + ".jpg");
            Files.copy(srcFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Đã lưu ảnh tại: " + destFile.getAbsolutePath());

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu ảnh: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveImageToResources(File src, String id) {
        try {
            File dest = new File("src/main/resources/cakeAvatar/" + id + ".jpg");
            if (!dest.getParentFile().exists()) dest.getParentFile().mkdirs();
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            File target = new File(getClass().getResource("/").toURI().getPath() + "/cakeAvatar/" + id + ".jpg");
            if (!target.getParentFile().exists()) target.getParentFile().mkdirs();
            Files.copy(src.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) { e.printStackTrace(); }
    }
}