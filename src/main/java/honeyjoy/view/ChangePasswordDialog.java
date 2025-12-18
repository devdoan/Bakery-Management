package honeyjoy.view;

import honeyjoy.service.EmployeeManager;
import javax.swing.*;
import java.awt.*;

public class ChangePasswordDialog extends JDialog {
    public ChangePasswordDialog(JFrame parent, EmployeeManager empMgr, String currentId) {
        super(parent, "Đổi Mật Khẩu Cá Nhân", true);
        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(4, 2, 10, 10));

        JPasswordField txtOld = new JPasswordField();
        JPasswordField txtNew = new JPasswordField();
        JPasswordField txtConfirm = new JPasswordField();
        JButton btnSave = new JButton("Xác Nhận");

        add(new JLabel("  Mật khẩu cũ:"));    add(txtOld);
        add(new JLabel("  Mật khẩu mới:"));   add(txtNew);
        add(new JLabel("  Nhập lại mới:"));   add(txtConfirm);
        add(new JLabel(""));                  add(btnSave);

        btnSave.addActionListener(e -> {
            String oldP = new String(txtOld.getPassword());
            String newP = new String(txtNew.getPassword());
            String confP = new String(txtConfirm.getPassword());

            if (!newP.equals(confP)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!");
                return;
            }
            try {
                empMgr.changePassword(currentId, oldP, newP);
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            }
        });
        setVisible(true);
    }
}