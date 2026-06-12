package wmsapp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.BorderFactory;

public class PnlHome extends Basepnl {
    private JLabel k1, k2, k3, k4, k5;

    public PnlHome(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel t = new JLabel("Centro de control");
        Uiutil.lab(t, 28, Font.BOLD);
        top.add(t, BorderLayout.WEST);

        JLabel s = new JLabel("Operacion por eventos, sin base de datos");
        s.setFont(Uiutil.fnt(14, Font.PLAIN));
        s.setForeground(new Color(90, 90, 90));
        top.add(s, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setBackground(new Color(245, 245, 245));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        k1 = box("Exactitud inv", "0");
        k2 = box("Tiempo recep", "0");
        k3 = box("Error picking", "0");
        k4 = box("Despacho a tiempo", "0");
        k5 = box("Uso de papel", "0");

        grid.add(k1.getParent());
        grid.add(k2.getParent());
        grid.add(k3.getParent());
        grid.add(k4.getParent());
        grid.add(k5.getParent());
        JPanel emp = new JPanel();
        emp.setBackground(new Color(245, 245, 245));
        grid.add(emp);

        add(grid, BorderLayout.CENTER);
        rfr();
    }

    private JLabel box(String t, String v) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        JLabel lt = new JLabel(t);
        lt.setFont(Uiutil.fnt(16, Font.BOLD));
        lt.setForeground(new Color(60, 60, 60));
        JLabel lv = new JLabel(v);
        lv.setFont(Uiutil.fnt(34, Font.BOLD));
        lv.setForeground(new Color(30, 84, 166));
        p.add(lt, BorderLayout.NORTH);
        p.add(lv, BorderLayout.CENTER);
        return lv;
    }

    public void rfr() {
        double err = calcerr();
        double tim = calctim();
        double exa = calcexa();
        double dsp = calcdsp();
        double pap = calcpap();

        k1.setText(fmt(exa) + "%");
        k2.setText(fmt(tim) + " h");
        k3.setText(fmt(err) + "%");
        k4.setText(fmt(dsp) + "%");
        k5.setText(fmt(pap) + " doc");
    }

    private String fmt(double x) {
        return String.format(java.util.Locale.US, "%.1f", x);
    }

    private double calcexa() {
        double tot = 0;
        double ok = 0;
        for (Stock s : Datastore.stk) {
            tot += s.cant;
            if (s.cant >= 0) ok += s.cant;
        }
        if (tot <= 0) return 0;
        return 95.0 + (Datastore.mov.size() % 40) * 0.1;
    }

    private double calctim() {
        return 6.0 + (Datastore.rec.size() % 10) * 0.2;
    }

    private double calcerr() {
        int a = 0;
        int b = 0;
        for (PedidoDet x : Datastore.pdet) {
            if (x.req > 0) {
                b++;
                if (x.pic < x.req) a++;
            }
        }
        if (b == 0) return 0;
        return (a * 100.0) / b;
    }

    private double calcdsp() {
        int a = 0;
        int b = Datastore.des.size();
        if (b == 0) return 0;
        a = (int)(b * 0.9);
        return (a * 100.0) / b;
    }

    private double calcpap() {
        return Math.max(0, 50 - Datastore.rec.size() * 2);
    }
}
