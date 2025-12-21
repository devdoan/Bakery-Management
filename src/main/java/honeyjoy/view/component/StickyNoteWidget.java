package honeyjoy.view.component;

import honeyjoy.model.note.StickyNote;
import honeyjoy.service.NoteService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StickyNoteWidget extends JPanel {
    private final StickyNote note;
    private final String currentUserId;
    private final NoteService service;
    private final JLayeredPane parentLayer; // Để xóa chính nó khỏi giao diện

    private Point initialClick;

    public StickyNoteWidget(StickyNote note, String currentUserId, NoteService service, JLayeredPane parentLayer) {
        this.note = note;
        this.currentUserId = currentUserId;
        this.service = service;
        this.parentLayer = parentLayer;

        initComponents();
        setupDrag();

        // Load vị trí cũ
        setBounds(note.getX(), note.getY(), 200, 180);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.decode(note.getColorHex()));
        setBorder(BorderFactory.createLineBorder(new Color(200, 200, 0), 1));

        // --- HEADER (Sender + Close) ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(5, 5, 0, 5));

        JLabel lblFrom = new JLabel("From: " + note.getSenderName());
        lblFrom.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 11));

        JButton btnClose = new JButton("X");
        styleButton(btnClose);
        btnClose.setForeground(Color.RED);
        btnClose.setToolTipText("Xóa note này vào thùng rác");
        btnClose.addActionListener(e -> deleteNote());

        header.add(lblFrom, BorderLayout.CENTER);
        header.add(btnClose, BorderLayout.EAST);

        // --- CONTENT ---
        JTextArea txtContent = new JTextArea(note.getContent());
        txtContent.setWrapStyleWord(true);
        txtContent.setLineWrap(true);
        txtContent.setOpaque(false);
        txtContent.setEditable(false);
        txtContent.setFont(new Font("Comic Sans MS", Font.PLAIN, 13)); // Font kiểu viết tay
        txtContent.setBorder(new EmptyBorder(5, 5, 5, 5));

        // --- FOOTER (Checkmark) ---
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);

        JCheckBox chkRead = new JCheckBox("Đã đọc");
        chkRead.setOpaque(false);
        chkRead.setSelected(note.isReadBy(currentUserId));
        chkRead.setFont(new Font("Segoe UI", Font.PLAIN, 10));

        // Nếu đã đọc rồi thì disable hoặc vẫn để đó tùy logic
        chkRead.addActionListener(e -> {
            if (chkRead.isSelected()) {
                note.markRead(currentUserId);
                service.updateNote(note);
            }
        });

        footer.add(chkRead);

        add(header, BorderLayout.NORTH);
        add(txtContent, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void setupDrag() {
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
                getComponentAt(initialClick);
                // Đưa note lên trên cùng khi click vào
                parentLayer.moveToFront(StickyNoteWidget.this);
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                // Logic kéo thả
                int thisX = getLocation().x;
                int thisY = getLocation().y;

                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;

                int X = thisX + xMoved;
                int Y = thisY + yMoved;

                setLocation(X, Y);

                // Lưu vị trí mới
                note.setX(X);
                note.setY(Y);
                service.updateNote(note);
            }
        });
    }

    private void deleteNote() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Gỡ note này khỏi màn hình?\n(Vẫn được lưu trong hệ thống)",
                "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            note.markDeleted(currentUserId);
            service.updateNote(note);
            // Xóa khỏi UI
            parentLayer.remove(this);
            parentLayer.revalidate();
            parentLayer.repaint();
        }
    }

    private void styleButton(JButton btn) {
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(0,0,0,0));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}