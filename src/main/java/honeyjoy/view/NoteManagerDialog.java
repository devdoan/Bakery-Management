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

        setSize(800, 500);
        setLocationRelativeTo(parent);

        tabbedPane = new JTabbedPane();

        // Tab 1: Tạo note mới
        tabbedPane.addTab("Soạn Note Mới", createComposePanel());

        // Tab 2: Lịch sử gửi đi (Hoặc quản lý toàn bộ nếu là Manager)
        String title = (currentUser instanceof Manager) ? "Quản Lý Tất Cả Note" : "Note Đã Gửi";
        tabbedPane.addTab(title, createHistoryPanel());

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createComposePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Chọn người nhận (List checkbox hoặc JList)
        JPanel pnlReceivers = new JPanel(new BorderLayout());
        pnlReceivers.setBorder(BorderFactory.createTitledBorder("Chọn Người Nhận"));

        DefaultListModel<Employee> listModel = new DefaultListModel<>();
        for(Employee e : empManager.getAllEmployees()) {
            if (!e.getId().equals(currentUser.getId())) { // Không gửi cho chính mình
                listModel.addElement(e);
            }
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
        pnlReceivers.setPreferredSize(new Dimension(200, 0));

        // Nội dung
        JTextArea txtContent = new JTextArea();
        txtContent.setBorder(BorderFactory.createTitledBorder("Nội dung Note"));
        txtContent.setLineWrap(true);

        // Nút gửi
        JButton btnSend = new JButton("GỬI NOTE (DÁN LÊN MÀN HÌNH HỌ)");
        btnSend.setBackground(new Color(46, 204, 113));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnSend.addActionListener(e -> {
            List<Employee> selected = listEmp.getSelectedValuesList();
            String content = txtContent.getText().trim();

            if (selected.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa chọn người nhận!");
                return;
            }
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa nhập nội dung!");
                return;
            }

            List<String> receiverIds = new ArrayList<>();
            for(Employee emp : selected) receiverIds.add(emp.getId());

            StickyNote note = new StickyNote(currentUser.getId(), currentUser.getName(), receiverIds, content);
            noteService.sendNote(note);

            JOptionPane.showMessageDialog(this, "Đã gửi thành công!");
            txtContent.setText("");
            listEmp.clearSelection();

            // Chuyển sang tab lịch sử để xem
            tabbedPane.setSelectedIndex(1);
            // Cần refresh lại bảng lịch sử (Logic refresh ở dưới)
        });

        p.add(pnlReceivers, BorderLayout.WEST);
        p.add(new JScrollPane(txtContent), BorderLayout.CENTER);
        p.add(btnSend, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout());

        String[] cols = {"Ngày Gửi", "Người Gửi", "Người Nhận", "Nội Dung", "Trạng Thái", "Đã xóa bởi"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);

        boolean isManager = currentUser instanceof Manager;
        List<StickyNote> history = noteService.getHistoryNotes(currentUser.getId(), isManager);

        for(StickyNote n : history) {
            String receivers = String.join(", ", n.getReceiverIds());

            // Tính trạng thái đọc
            long readCount = n.getReceiverIds().stream().filter(n::isReadBy).count();
            String status = readCount + "/" + n.getReceiverIds().size() + " đã đọc";

            // Tính trạng thái xóa
            List<String> deleters = new ArrayList<>(n.getDeletedStatus().keySet());
            String delInfo = deleters.isEmpty() ? "-" : String.join(", ", deleters);

            model.addRow(new Object[]{
                    n.getCreatedDate(),
                    n.getSenderName(),
                    receivers,
                    n.getContent(),
                    status,
                    delInfo
            });
        }

        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Làm mới danh sách");
        btnRefresh.addActionListener(e -> {
            // Logic reload table (đơn giản là đóng mở lại dialog hoặc trích xuất hàm load)
            dispose();
            new NoteManagerDialog((JFrame)getParent(), noteService, empManager, currentUser);
        });
        p.add(btnRefresh, BorderLayout.SOUTH);

        return p;
    }
}