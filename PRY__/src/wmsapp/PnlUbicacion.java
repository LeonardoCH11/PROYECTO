package wmsapp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

public class PnlUbicacion extends Basepnl {
    private DefaultTableModel mstk;
    private JTable tstk;

    private JComboBox<String> cpro, clot, cubi;
    private JTextField cant;

    public PnlUbicacion(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Confirmar ubicacion");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 8;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("Producto");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        cpro = new JComboBox<>();
        cpro.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cpro, c);

        c.gridx++;
        JLabel l2 = new JLabel("Lote");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        clot = new JComboBox<>();
        clot.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(clot, c);

        c.gridx++;
        JLabel l3 = new JLabel("Ubicacion");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        cubi = new JComboBox<>();
        cubi.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cubi, c);

        c.gridx++;
        JLabel l4 = new JLabel("Cant");
        Uiutil.lab(l4, 14, Font.BOLD);
        top.add(l4, c);

        c.gridx++;
        cant = new JTextField(8);
        Uiutil.fld(cant, 14);
        top.add(cant, c);

        c.gridx = 0; c.gridy++;
        JButton bok = new JButton("Ubicar");
        Uiutil.btn(bok, 14);
        top.add(bok, c);

        JButton bblo = new JButton("Bloquear Q-00-01");
        Uiutil.btn2(bblo, 14);
        c.gridx++;
        top.add(bblo, c);

        add(top, BorderLayout.NORTH);

        mstk = new DefaultTableModel(new Object[]{"Id","Pro","Ubi","Lote","Cant"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tstk = new JTable(mstk);
        Uiutil.tbl(tstk);
        add(Uiutil.scr(tstk), BorderLayout.CENTER);

        bok.addActionListener(e -> dook());
        bblo.addActionListener(e -> doq());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        for (Producto x : Datastore.pro) mp.addElement(x.cod + " - " + x.nom);
        cpro.setModel(mp);

        DefaultComboBoxModel<String> ml = new DefaultComboBoxModel<>();
        for (Lote x : Datastore.lot) ml.addElement(x.cod);
        clot.setModel(ml);

        DefaultComboBoxModel<String> mu = new DefaultComboBoxModel<>();
        for (Ubicacion x : Datastore.ubi) mu.addElement(x.cod + (x.bloq ? " (B)" : ""));
        cubi.setModel(mu);

        mstk.setRowCount(0);
        for (Stock s : Datastore.stk) {
            mstk.addRow(new Object[]{s.id, s.pro, s.ubi, s.lot, s.cant});
        }
    }

    private void dook() {
        String sp = (String)cpro.getSelectedItem();
        String cp = sp == null ? "" : sp.split(" - ")[0].trim();
        String cl = (String)clot.getSelectedItem();
        String su = (String)cubi.getSelectedItem();
        String cu = su == null ? "" : su.replace("(B)", "").trim();
        double ct = todbl(cant.getText());
        String r = Wmssvc.ubicar(ses.usr, cp, cu, cl, ct);
        if (!r.equals("OK")) {
            JOptionPane.showMessageDialog(this, r);
            return;
        }
        cant.setText("");
        rfr();
    }

    private void doq() {
        Ubicacion u = Datastore.getubi("Q-00-01");
        if (u == null) return;
        u.bloq = !u.bloq;
        Datastore.addaud(ses.usr, "UBI_BLOQ", "Q-00-01 " + (u.bloq ? "ON" : "OFF"));
        rfr();
    }

    private double todbl(String s) {
        try {
            return Double.parseDouble(s.trim().replace(",", "."));
        } catch (Exception ex) {
            return 0;
        }
    }
}
