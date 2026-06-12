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

public class PnlDevolucion extends Basepnl {
    private DefaultTableModel mdes, mdev;
    private JTable tdes, tdev;

    private JComboBox<String> cdes, cpro, cdec, cubi, clot;
    private JTextField mot, cant;

    public PnlDevolucion(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Gestionar devolucion");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 10;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("Despacho");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        cdes = new JComboBox<>();
        cdes.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cdes, c);

        c.gridx++;
        JLabel l2 = new JLabel("Producto");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        cpro = new JComboBox<>();
        cpro.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cpro, c);

        c.gridx++;
        JLabel l3 = new JLabel("Motivo");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        mot = new JTextField(10);
        Uiutil.fld(mot, 14);
        top.add(mot, c);

        c.gridx++;
        JLabel l4 = new JLabel("Decision");
        Uiutil.lab(l4, 14, Font.BOLD);
        top.add(l4, c);

        c.gridx++;
        cdec = new JComboBox<>(new String[]{"REUBICAR","CUARENTENA","PROVEEDOR"});
        cdec.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cdec, c);

        c.gridx = 0; c.gridy++;
        JLabel l5 = new JLabel("Cant");
        Uiutil.lab(l5, 14, Font.BOLD);
        top.add(l5, c);

        c.gridx++;
        cant = new JTextField(8);
        Uiutil.fld(cant, 14);
        top.add(cant, c);

        c.gridx++;
        JLabel l6 = new JLabel("Ubi");
        Uiutil.lab(l6, 14, Font.BOLD);
        top.add(l6, c);

        c.gridx++;
        cubi = new JComboBox<>();
        cubi.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cubi, c);

        c.gridx++;
        JLabel l7 = new JLabel("Lote");
        Uiutil.lab(l7, 14, Font.BOLD);
        top.add(l7, c);

        c.gridx++;
        clot = new JComboBox<>();
        clot.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(clot, c);

        c.gridx++;
        JButton bok = new JButton("Registrar");
        Uiutil.btn(bok, 14);
        top.add(bok, c);

        add(top, BorderLayout.NORTH);

        mdes = new DefaultTableModel(new Object[]{"Id","Pid","Guia","Fec"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tdes = new JTable(mdes);
        Uiutil.tbl(tdes);

        mdev = new DefaultTableModel(new Object[]{"Id","Did","Pro","Mot","Dec","Cant"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tdev = new JTable(mdev);
        Uiutil.tbl(tdev);

        JPanel cen = new JPanel(new BorderLayout());
        cen.setBackground(Color.WHITE);
        cen.add(Uiutil.scr(tdes), BorderLayout.CENTER);
        cen.add(Uiutil.scr(tdev), BorderLayout.SOUTH);
        add(cen, BorderLayout.CENTER);

        bok.addActionListener(e -> doreg());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> md = new DefaultComboBoxModel<>();
        mdes.setRowCount(0);
        for (Despacho d : Datastore.des) {
            mdes.addRow(new Object[]{d.id, d.pid, d.guia, d.fec});
            md.addElement(d.id + " - " + d.guia);
        }
        cdes.setModel(md);

        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        for (Producto x : Datastore.pro) mp.addElement(x.cod + " - " + x.nom);
        cpro.setModel(mp);

        DefaultComboBoxModel<String> mu = new DefaultComboBoxModel<>();
        for (Ubicacion x : Datastore.ubi) {
            if (!x.cod.equals("Q-00-01")) mu.addElement(x.cod + (x.bloq ? " (B)" : ""));
        }
        cubi.setModel(mu);

        DefaultComboBoxModel<String> ml = new DefaultComboBoxModel<>();
        for (Lote x : Datastore.lot) ml.addElement(x.cod);
        clot.setModel(ml);

        mdev.setRowCount(0);
        for (Devolucion d : Datastore.dev) {
            mdev.addRow(new Object[]{d.id, d.did, d.pro, d.mot, d.dec, d.cant});
        }
    }

    private Integer curdid() {
        String s = (String)cdes.getSelectedItem();
        if (s == null) return null;
        try {
            return Integer.parseInt(s.split(" - ")[0].trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private void doreg() {
        Integer did = curdid();
        if (did == null) {
            JOptionPane.showMessageDialog(this, "No hay despacho");
            return;
        }
        String sp = (String)cpro.getSelectedItem();
        String cp = sp == null ? "" : sp.split(" - ")[0].trim();
        String dc = (String)cdec.getSelectedItem();
        String mt = mot.getText();
        double ct = todbl(cant.getText());
        String su = (String)cubi.getSelectedItem();
        String cu = su == null ? "" : su.replace("(B)", "").trim();
        String cl = (String)clot.getSelectedItem();
        String r = Wmssvc.devol(ses.usr, did.intValue(), cp, mt, dc, ct, cu, cl);
        if (!r.equals("OK")) {
            JOptionPane.showMessageDialog(this, r);
            return;
        }
        mot.setText(""); cant.setText("");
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
