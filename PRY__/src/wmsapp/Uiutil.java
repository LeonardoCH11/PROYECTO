package wmsapp;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;

public class Uiutil {
    public static Font fnt(int sz, int st) {
        return new Font("Segoe UI", st, sz);
    }

    public static void lab(JLabel x, int sz, int st) {
        x.setFont(fnt(sz, st));
        x.setForeground(new Color(20, 20, 20));
    }

    public static void fld(JTextField x, int sz) {
        x.setFont(fnt(sz, Font.PLAIN));
        x.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 210, 210)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void btn(JButton x, int sz) {
        x.setFont(fnt(sz, Font.BOLD));
        x.setFocusPainted(false);
        x.setBackground(new Color(30, 84, 166));
        x.setForeground(Color.WHITE);
        x.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
    }

    public static void btn2(JButton x, int sz) {
        x.setFont(fnt(sz, Font.BOLD));
        x.setFocusPainted(false);
        x.setBackground(new Color(38, 38, 38));
        x.setForeground(Color.WHITE);
        x.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
    }

    public static void tbl(JTable t) {
        t.setRowHeight(30);
        t.setFont(fnt(14, Font.PLAIN));
        t.getTableHeader().setFont(fnt(14, Font.BOLD));
    }

    public static JScrollPane scr(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        return sp;
    }

    public static void pad(JComponent c) {
        c.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }
}
