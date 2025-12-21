package honeyjoy.view;

import honeyjoy.model.employee.Employee;
import honeyjoy.model.employee.Manager;
import honeyjoy.model.note.StickyNote;
import honeyjoy.service.EmployeeManager;
import honeyjoy.service.NoteService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NoteManagerDialog extends JDialog {
    private final NoteService noteService;
    private final EmployeeManager empManager;
    private final Employee currentUser;
    private JTabbedPane tabbedPane;

    public NoteManagerDialog(JFrame parent, NoteService ns, EmployeeManager em, Employee user) {
        super(parent, "Trung Tâm Tin Nhắn Sticky Note", true);
        this.noteService = ns;
        this.empManager = em;
        this.currentUser = user;

        setSize(950, 600); // Tăng kích thước
        setLocationRelativeTo(parent);

        tabbedPane = new JTabbedPane();

        // Tab 1: Soạn
        tabbedPane.addTab("Soạn Note Mới", createComposePanel());

        // Tab 2: Hộp thư đến (Để mở lại note đã tắt)
        tabbedPane.addTab("Hộp Thư Đến (Ghim lại Note)", createInboxPanel());

        // Tab 3: Quản lý / Đã gửi (Để thu hồi)
        String title = (currentUser instanceof Manager) ? "Quản Lý Tất Cả (Admin)" : "Note Đã Gửi";
        tabbedPane.addTab(title, createHistoryPanel());

        add(tabbedPane);
        setVisible(true);
    }

    // --- TAB 1: SOẠN THẢO (Giữ nguyên logic cũ) ---
    private JPanel createComposePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JPanel pnlReceivers = new JPanel(new BorderLayout());
        pnlReceivers.setBorder(BorderFactory.createTitledBorder("Chọn Người Nhận"));
        DefaultListModel<Employee> listModel = new DefaultListModel<>();
        for(Employee e : empManager.getAllEmployees()) {
            if (!e.getId().equals(currentUser.getId())) listModel.addElement(e);
        }
        JList<Employee> listEmp = new JList<>(listModel);
        listEmp.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Employee e = (Employee) value;
                setText(e.getName() + " (" + (e instanceof Manager ? "QL" : "NV") + ")");
                return this;
            }
        });
        pnlReceivers.add(new JScrollPane(listEmp), BorderLayout.CENTER);
        pnlReceivers.setPreferredSize(new Dimension(250, 0));

        JTextArea txtContent = new JTextArea();
        txtContent.setBorder(BorderFactory.createTitledBorder("Nội dung Note"));
        txtContent.setLineWrap(true);
        txtContent.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton btnSend = new JButton("GỬI NOTE (DÁN LÊN MÀN HÌNH HỌ)");
        btnSend.setBackground(new Color(46, 204, 113));
        btnSend.setForeground(Color.WHITE);
        btnSend.setPreferredSize(new Dimension(100, 45));

        btnSend.addActionListener(e -> {
            List<Employee> selected = listEmp.getSelectedValuesList();
            String content = txtContent.getText().trim();
            if (selected.isEmpty() || content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chọn người nhận và nhập nội dung!"); return;
            }
            List<String> receiverIds = new ArrayList<>();
            for(Employee emp : selected) receiverIds.add(emp.getId());

            StickyNote note = new StickyNote(currentUser.getId(), currentUser.getName(), receiverIds, content);
            noteService.sendNote(note);
            JOptionPane.showMessageDialog(this, "Đã gửi!");
            txtContent.setText(""); listEmp.clearSelection();

            // Refresh 2 tab kia
            refreshTab(1); refreshTab(2);
        });

        p.add(pnlReceivers, BorderLayout.WEST);
        p.add(new JScrollPane(txtContent), BorderLayout.CENTER);
        p.add(btnSend, BorderLayout.SOUTH);
        return p;
    }

    // --- TAB 2: HỘP THƯ ĐẾN (Xử lý MỞ LẠI NOTE) ---
    private JPanel createInboxPanel() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Ngày Nhận", "Người Gửi", "Nội Dung", "Trạng Thái Hiển Thị"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        // Load data
        List<StickyNote> inbox = noteService.getInboxNotes(currentUser.getId());
        for(StickyNote n : inbox) {
            boolean isHidden = n.isClosedFor(currentUser.getId());
            model.addRow(new Object[]{
                    n.getId(), n.getCreatedDate(), n.getSenderName(), n.getContent(),
                    isHidden ? "Đã tắt (Ẩn)" : "Đang hiện"
            });
        }

        // Ẩn cột ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        JButton btnReopen = new JButton("Ghim lại lên màn hình (Mở lại)");
        btnReopen.setBackground(new Color(52, 152, 219));
        btnReopen.setForeground(Color.WHITE);

        btnReopen.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row < 0) return;
            String noteId = (String) table.getModel().getValueAt(row, 0);
            String status = (String) table.getModel().getValueAt(row, 4);

            if (status.contains("Đang hiện")) {
                JOptionPane.showMessageDialog(this, "Note này đang hiện rồi!");
            } else {
                noteService.reopenNote(noteId, currentUser.getId());
                JOptionPane.showMessageDialog(this, "Đã ghim lại note!");
                refreshTab(1); // Refresh chính tab này
            }
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnReopen, BorderLayout.SOUTH);
        return p;
    }

    // --- TAB 3: LỊCH SỬ / QUẢN LÝ (Xử lý THU HỒI) ---
    private JPanel createHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout());
        String[] cols = {"ID", "Ngày Gửi", "Người Gửi", "Người Nhận", "Nội Dung", "Trạng Thái"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        boolean isManager = currentUser instanceof Manager;
        List<StickyNote> history = noteService.getHistoryNotes(currentUser.getId(), isManager);

        for(StickyNote n : history) {
            // [LOGIC MỚI] Dịch ID sang Tên
            List<String> receiverNames = new ArrayList<>();
            for (String rid : n.getReceiverIds()) {
                Employee e = empManager.findById(rid); // Hàm này giờ đã là public
                if (e != null) {
                    receiverNames.add(e.getName());
                } else {
                    receiverNames.add(rid); // Nếu tìm không ra thì hiển thị tạm ID
                }
            }
            String receivers = String.join(", ", receiverNames); // Nối các tên lại bằng dấu phẩy

            // Tính trạng thái (Code cũ)
            String status;
            if (n.isRecalled()) {
                status = n.getRecallStatusDetail(n.getReceiverIds().get(0));
            } else {
                long readCount = n.getReceiverIds().stream().filter(n::isReadBy).count();
                status = "Đang gửi (" + readCount + "/" + n.getReceiverIds().size() + " đã đọc)";
            }

            model.addRow(new Object[]{
                    n.getId(), n.getCreatedDate(), n.getSenderName(), receivers, n.getContent(), status
            });
        }

        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(5).setPreferredWidth(200);

        JButton btnRecall = new JButton("THU HỒI NOTE NÀY");
        btnRecall.setBackground(new Color(231, 76, 60));
        btnRecall.setForeground(Color.WHITE);

        btnRecall.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row < 0) { JOptionPane.showMessageDialog(this, "Chọn note cần thu hồi!"); return; }

            String noteId = (String) table.getModel().getValueAt(row, 0);
            String noteContent = (String) table.getModel().getValueAt(row, 4);
            String currentStatus = (String) table.getModel().getValueAt(row, 5);

            if (currentStatus.contains("Thu hồi")) {
                JOptionPane.showMessageDialog(this, "Note này đã bị thu hồi rồi!");
                return;
            }

            if (JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn thu hồi?\nNgười nhận sẽ không thấy note này nữa.", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                noteService.recallNote(noteId, currentUser.getId(), currentUser.getName());
                JOptionPane.showMessageDialog(this, "Đã thu hồi thành công!");
                refreshTab(2); // Refresh tab history
            }
        });

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnRecall, BorderLayout.SOUTH);
        return p;
    }

    // Hàm tiện ích để refresh lại tab khi chuyển hoặc thao tác xong
    private void refreshTab(int index) {
        if (index == 1) tabbedPane.setComponentAt(1, createInboxPanel());
        if (index == 2) tabbedPane.setComponentAt(2, createHistoryPanel());
    }
}