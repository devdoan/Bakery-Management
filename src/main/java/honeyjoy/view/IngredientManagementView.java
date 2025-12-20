package honeyjoy.view;

import com.formdev.flatlaf.FlatClientProperties;
import honeyjoy.model.inventory.Ingredient;
import honeyjoy.model.inventory.IngredientBatch;
import honeyjoy.service.InventoryService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class IngredientManagementView extends JFrame {

    private final InventoryService inventoryService;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    // Màu chủ đạo (Để RGB thì dễ hình dung màu hơn HEX, bộ in màu của Intellij không gợi ý HẼ)
    private static final Color THEME_COLOR = Color.decode("#d72638");

    public IngredientManagementView(InventoryService invService) {
        this.inventoryService = invService;
        initFrame();
        initComponents();
        loadDataToTable();
        setVisible(true);
    }

    private void initFrame() {
        setTitle("Quản Lý Kho Nguyên Liệu");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    private void initComponents() {
        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(THEME_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("DANH SÁCH NGUYÊN LIỆU");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm kiếm nguyên liệu...");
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
        String[] columnNames = {"Mã NL", "Tên Nguyên Liệu", "Đơn Vị", "Tồn Kho Hiện Tại"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        this.add(scrollPane, BorderLayout.CENTER);

        // --- TOOLBAR BUTTONS ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        bottomPanel.setBackground(Color.WHITE);

        JButton btnAdd = new JButton("Thêm Mới");
        styleButton(btnAdd, new Color(41, 128, 185)); // Xanh dương

        JButton btnEdit = new JButton("Sửa Thông Tin");
        styleButton(btnEdit, new Color(142, 68, 173)); // Tím

        JButton btnImport = new JButton("Nhập Hàng (Về Kho)");
        styleButton(btnImport, new Color(243, 156, 18)); // Cam

        // Nút điều chỉnh kho
        JButton btnManageBatch = new JButton("Chi Tiết Lô / Điều Chỉnh");
        styleButton(btnManageBatch, Color.DARK_GRAY);
        btnManageBatch.setToolTipText("Xem chi tiết các lô hàng, xóa lô sai hoặc xuất hủy/cộng thêm");

        JButton btnDelete = new JButton("Xóa Nguyên Liệu");
        styleButton(btnDelete, new Color(192, 57, 43)); // Đỏ

        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(btnImport);
        bottomPanel.add(btnManageBatch);
        bottomPanel.add(btnDelete);

        this.add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENTS ---
        btnAdd.addActionListener(e -> showEditorDialog(null));

        btnEdit.addActionListener(e -> {
            Ingredient ing = getSelectedIngredient();
            if (ing != null) showEditorDialog(ing);
        });

        btnImport.addActionListener(e -> {
            Ingredient ing = getSelectedIngredient();
            if (ing != null) showImportDialog(ing);
        });

        // Sự kiện mở Dialog quản lý Lô & Điều chỉnh
        btnManageBatch.addActionListener(e -> {
            Ingredient ing = getSelectedIngredient();
            if (ing != null) showBatchManagementDialog(ing);
        });

        btnDelete.addActionListener(e -> handleDelete());
    }

    // --- HÀM LOAD DATA ---
    private void loadDataToTable() {
        tableModel.setRowCount(0);
        List<Ingredient> ingredients = inventoryService.getAllIngredients();
        for (Ingredient ing : ingredients) {
            tableModel.addRow(new Object[]{
                    ing.getId(),
                    ing.getName(),
                    ing.getUnit(),
                    String.format("%,.2f", ing.getTotalStock())
            });
        }
    }

    private Ingredient getSelectedIngredient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng trên bảng!");
            return null;
        }
        String id = (String) table.getValueAt(row, 0);
        return inventoryService.getIngredientById(id);
    }

    private void filterTable(String query) {
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        if (query.trim().length() == 0) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + query));
    }

    private void handleDelete() {
        Ingredient ing = getSelectedIngredient();
        if (ing == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xóa nguyên liệu [" + ing.getName() + "]?\nToàn bộ tồn kho sẽ mất.", "Cảnh báo", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            inventoryService.deleteIngredient(ing.getId());
            loadDataToTable();
            JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
        }
    }

    // =========================================================================
    // EDITOR (THÊM / SỬA THÔNG TIN CƠ BẢN)
    // =========================================================================
    private void showEditorDialog(Ingredient ingEdit) {
        JDialog dialog = new JDialog(this, (ingEdit == null) ? "Thêm Nguyên Liệu Mới" : "Sửa Nguyên Liệu", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JComboBox<String> cboUnit = new JComboBox<>(new String[]{"kg", "g", "lít", "ml", "quả", "thùng", "bao"});
        cboUnit.setEditable(true);

        if (ingEdit != null) {
            txtId.setText(ingEdit.getId());
            txtId.setEditable(false);
            txtName.setText(ingEdit.getName());
            cboUnit.setSelectedItem(ingEdit.getUnit());
        }

        int row = 0;
        addFormRow(dialog, "Mã NL (ID):", txtId, gbc, row++);
        addFormRow(dialog, "Tên Nguyên Liệu:", txtName, gbc, row++);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; dialog.add(new JLabel("Đơn Vị Tính:"), gbc);
        gbc.gridx = 1; dialog.add(cboUnit, gbc); row++;

        JButton btnSave = new JButton("LƯU THÔNG TIN");
        styleButton(btnSave, THEME_COLOR);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        dialog.add(btnSave, gbc);

        btnSave.addActionListener(e -> {
            try {
                if (txtId.getText().isEmpty() || txtName.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Vui lòng nhập Mã và Tên!");
                    return;
                }
                String unit = cboUnit.getSelectedItem().toString();

                if (ingEdit == null) {
                    if (inventoryService.getIngredientById(txtId.getText()) != null) {
                        JOptionPane.showMessageDialog(dialog, "Mã ID đã tồn tại!");
                        return;
                    }
                    Ingredient newIng = new Ingredient(txtId.getText(), txtName.getText(), unit, 0);
                    inventoryService.addNewIngredient(newIng);
                } else {
                    // --- SỬA LỖI: CẬP NHẬT DỮ LIỆU MỚI VÀO OBJECT ---
                    ingEdit.setName(txtName.getText()); // Lấy tên mới từ ô nhập

                    if (cboUnit.getSelectedItem() != null) {
                        ingEdit.setUnit(cboUnit.getSelectedItem().toString()); // Lấy đơn vị mới
                    }

                    // Sau khi gán giá trị mới thì mới gọi lưu
                    inventoryService.updateIngredient(ingEdit);
                }
                loadDataToTable();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Lưu thành công!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi: " + ex.getMessage());
            }
        });
        dialog.setVisible(true);
    }

    // =========================================================================
    // NHẬP KHO (IMPORT STOCK)
    // =========================================================================
    private void showImportDialog(Ingredient ing) {
        JDialog dialog = new JDialog(this, "Nhập Kho: " + ing.getName(), true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(6, 1, 10, 10));

        JLabel lblInfo = new JLabel("<html>Nhập số lượng hàng về kho.<br>Hệ thống sẽ tạo lô (Batch) mới.</html>", SwingConstants.CENTER);

        JPanel pnlQty = new JPanel();
        pnlQty.add(new JLabel("Số lượng (" + ing.getUnit() + "): "));
        JSpinner spinQty = new JSpinner(new SpinnerNumberModel(10.0, 0.1, 10000.0, 1.0));
        pnlQty.add(spinQty);

        JPanel pnlCost = new JPanel();
        pnlCost.add(new JLabel("Tổng Tiền Nhập (VND): "));
        JSpinner spinCost = new JSpinner(new SpinnerNumberModel(100000.0, 0.0, 1000000000.0, 1000.0));
        spinCost.setPreferredSize(new Dimension(100, 25));
        pnlCost.add(spinCost);

        JPanel pnlShelf = new JPanel();
        pnlShelf.add(new JLabel("Hạn sử dụng (Ngày): "));
        JSpinner spinShelf = new JSpinner(new SpinnerNumberModel(30, 1, 1000, 1));
        pnlShelf.add(spinShelf);

        JButton btnConfirm = new JButton("XÁC NHẬN NHẬP");
        styleButton(btnConfirm, new Color(243, 156, 18));

        btnConfirm.addActionListener(e -> {
            try {
                double qty = ((Number) spinQty.getValue()).doubleValue();
                double cost = ((Number) spinCost.getValue()).doubleValue();
                int days = (int) spinShelf.getValue();

                inventoryService.importIngredient(ing.getId(), qty, days, cost);

                JOptionPane.showMessageDialog(dialog, "Nhập kho thành công!\n+" + qty + " " + ing.getUnit());
                loadDataToTable();
                dialog.dispose();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Lỗi xảy ra: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(lblInfo);
        dialog.add(pnlQty);
        dialog.add(pnlCost);
        dialog.add(pnlShelf);
        dialog.add(new JLabel(""));
        dialog.add(btnConfirm);
        dialog.setVisible(true);
    }

    // =========================================================================
    // QUẢN LÝ LÔ (ĐÃ CÓ TÍNH NĂNG SỬA HẠN SỬ DỤNG)
    // =========================================================================
    private void showBatchManagementDialog(Ingredient ing) {
        JDialog dialog = new JDialog(this, "Chi Tiết Lô Hàng: " + ing.getName(), true);
        dialog.setSize(900, 550); // Mở rộng chiều ngang chút
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // --- BẢNG DANH SÁCH LÔ ---
        String[] columns = {"Mã Lô", "Ngày Nhập", "Hết Hạn", "SL Ban Đầu", "SL Hiện Tại"};
        DefaultTableModel batchModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable batchTable = new JTable(batchModel);
        batchTable.setRowHeight(30);
        batchTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        batchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        updateBatchTable(batchModel, ing);

        dialog.add(new JScrollPane(batchTable), BorderLayout.CENTER);

        // --- BUTTONS ---
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnDeleteBatch = new JButton("Xóa Lô Này");
        styleButton(btnDeleteBatch, new Color(192, 57, 43)); // Đỏ

        // Nút Sửa Hạn Sử Dụng
        JButton btnEditDate = new JButton("Sửa Hạn Sử Dụng");
        styleButton(btnEditDate, new Color(142, 68, 173)); // Tím

        JButton btnAdjust = new JButton("Sửa Số Lượng (+/-)");
        styleButton(btnAdjust, new Color(41, 128, 185)); // Xanh dương

        pnlActions.add(btnDeleteBatch);
        pnlActions.add(btnEditDate); // Thêm vào panel
        pnlActions.add(btnAdjust);
        dialog.add(pnlActions, BorderLayout.SOUTH);

        // -- Xóa Lô --
        btnDeleteBatch.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn lô cần xóa!");
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(dialog, "Xóa vĩnh viễn lô [" + batchCode + "]?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                inventoryService.removeIngredientBatch(ing.getId(), batchCode);
                updateBatchTable(batchModel, ing);
                loadDataToTable();
                JOptionPane.showMessageDialog(dialog, "Đã xóa lô!");
            }
        });

        // -- Sửa Hạn Sử Dụng --
        btnEditDate.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng chọn lô cần sửa HSD!", "Chưa chọn lô", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);

            // Lấy ngày cũ từ bảng (đang là dạng Object LocalDate hoặc String)
            Object oldDateObj = batchTable.getValueAt(row, 2);
            String oldDateStr = oldDateObj.toString();

            // Formatter cho ngày Việt Nam
            DateTimeFormatter vnFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            String input = JOptionPane.showInputDialog(dialog,
                    "Nhập hạn sử dụng mới cho lô " + batchCode + ":\n(Định dạng: ngày/tháng/năm)",
                    LocalDate.parse(oldDateStr).format(vnFormatter)); // Hiển thị ngày cũ dạng dd/MM/yyyy cho dễ sửa

            if (input != null && !input.isEmpty()) {
                try {
                    // Parse chuỗi nhập vào thành LocalDate
                    LocalDate newDate = LocalDate.parse(input, vnFormatter);

                    // Gọi Service cập nhật
                    inventoryService.updateBatchExpiry(ing.getId(), batchCode, newDate);

                    // Refresh
                    updateBatchTable(batchModel, ing);
                    JOptionPane.showMessageDialog(dialog, "Đã cập nhật HSD thành công!");

                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Ngày không hợp lệ! Vui lòng nhập đúng định dạng: dd/MM/yyyy (Ví dụ: 31/12/2025)", "Lỗi định dạng", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // -- Điều Chỉnh Số Lượng --
        btnAdjust.addActionListener(e -> {
            int row = batchTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dialog, "Bạn phải CHỌN MỘT LÔ để sửa!", "Chưa chọn lô", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String batchCode = (String) batchTable.getValueAt(row, 0);
            String currentQtyStr = (String) batchTable.getValueAt(row, 4);

            String msg = "Đang chọn lô: " + batchCode + "\nSố lượng hiện tại: " + currentQtyStr + "\n\nNhập số (+/-) để điều chỉnh:";
            String input = JOptionPane.showInputDialog(dialog, msg);

            if (input != null && !input.isEmpty()) {
                try {
                    double amount = Double.parseDouble(input);
                    if (amount == 0) return;
                    inventoryService.adjustBatchQuantity(ing.getId(), batchCode, amount);
                    updateBatchTable(batchModel, ing);
                    loadDataToTable();
                    JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Lỗi: " + ex.getMessage());
                }
            }
        });

        dialog.setVisible(true);
    }

    private void updateBatchTable(DefaultTableModel model, Ingredient ing) {
        model.setRowCount(0);
        List<IngredientBatch> batches = ing.getBatches();
        for (IngredientBatch b : batches) {
            model.addRow(new Object[]{
                    b.getBatchCode(),
                    b.getReceivedDate(),
                    b.getExpDate(),
                    String.format("%,.2f", b.getInitialQty()),
                    String.format("%,.2f", b.getCurrentQty())
            });
        }
    }

    // --- HELPERS ---
    private void addFormRow(JDialog dialog, String label, JTextField field, GridBagConstraints gbc, int row) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        dialog.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        field.setPreferredSize(new Dimension(200, 30));
        dialog.add(field, gbc);
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
    }
}