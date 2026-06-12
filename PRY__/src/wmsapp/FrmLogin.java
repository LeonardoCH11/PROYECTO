package wmsapp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import javax.swing.JOptionPane;

public class FrmLogin extends JFrame {
    private JTextField u;
    private JPasswordField p;

    public FrmLogin() {
        setTitle("WMS Static");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(new Color(246, 247, 250));

        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        Uiutil.pad(box);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 8, 8, 8);
        JLabel t = new JLabel("Ingreso");
        Uiutil.lab(t, 30, Font.BOLD);
        box.add(t, c);

        c.gridy++;
        JLabel su = new JLabel("Usuario");
        Uiutil.lab(su, 16, Font.BOLD);
        box.add(su, c);

        c.gridy++;
        c.fill = GridBagConstraints.HORIZONTAL;
        u = new JTextField(18);
        Uiutil.fld(u, 18);
        box.add(u, c);

        c.gridy++;
        c.fill = GridBagConstraints.NONE;
        JLabel sp = new JLabel("Clave");
        Uiutil.lab(sp, 16, Font.BOLD);
        box.add(sp, c);

        c.gridy++;
        c.fill = GridBagConstraints.HORIZONTAL;
        p = new JPasswordField(18);
        p.setFont(Uiutil.fnt(18, Font.PLAIN));
        p.setBorder(u.getBorder());
        box.add(p, c);

        c.gridy++;
        c.fill = GridBagConstraints.HORIZONTAL;
        JButton b = new JButton("Entrar");
        Uiutil.btn(b, 16);
        box.add(b, c);

        c.gridy++;
        JLabel h = new JLabel("Usuarios demo: admin admin123 | super super123 | oper oper123 | coord coord123");
        h.setFont(Uiutil.fnt(12, Font.PLAIN));
        h.setForeground(new Color(90, 90, 90));
        box.add(h, c);

        b.addActionListener(e -> doin());

        GridBagConstraints cw = new GridBagConstraints();
        cw.gridx = 0; cw.gridy = 0;
        cw.insets = new Insets(20, 20, 20, 20);
        wrap.add(box, cw);

        add(wrap, BorderLayout.CENTER);
        setLocationRelativeTo(null);
    }

    private void doin() {
        String us = u.getText();
        String pw = new String(p.getPassword());
        Usuario x = Authsvc.login(us, pw);
        if (x == null) {
            JOptionPane.showMessageDialog(this, "Credenciales invalidas");
            return;
        }
        FrmMain m = new FrmMain(x);
        m.setVisible(true);
        dispose();
    }
}
