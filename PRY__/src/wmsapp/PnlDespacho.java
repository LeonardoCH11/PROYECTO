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

public class PnlDespacho extends Basepnl {
    private DefaultTableModel mped, mdes;
    private JTable tped, tdes;

    private JComboBox<String> cped;
    private JTextField guia;

    public PnlDespacho(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Confirmar despacho");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 6;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("Pedido listo");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        cped = new JComboBox<>();
        cped.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cped, c);

        c.gridx++;
        JLabel l2 = new JLabel("Guia");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        guia = new JTextField(10);
        Uiutil.fld(guia, 14);
        top.add(guia, c);

        c.gridx++;
        JButton bok = new JButton("Despachar");
        Uiutil.btn(bok, 14);
        top.add(bok, c);

        add(top, BorderLayout.NORTH);

        mped = new DefaultTableModel(new Object[]{"Id","Cod","Est"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tped = new JTable(mped);
        Uiutil.tbl(tped);

        mdes = new DefaultTableModel(new Object[]{"Id","Pid","Guia","Fec"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tdes = new JTable(mdes);
        Uiutil.tbl(tdes);

        JPanel cen = new JPanel(new BorderLayout());
        cen.setBackground(Color.WHITE);
        cen.add(Uiutil.scr(tped), BorderLayout.CENTER);
        cen.add(Uiutil.scr(tdes), BorderLayout.SOUTH);
        add(cen, BorderLayout.CENTER);

        bok.addActionListener(e -> dodes());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        mped.setRowCount(0);
        for (Pedido x : Datastore.ped) {
            mped.addRow(new Object[]{x.id, x.cod, x.est});
            if (x.est.equals("PICK_OK")) mp.addElement(x.id + " - " + x.cod);
        }
        cped.setModel(mp);

        mdes.setRowCount(0);
        for (Despacho d : Datastore.des) {
            mdes.addRow(new Object[]{d.id, d.pid, d.guia, d.fec});
        }
    }

    private Integer curpid() {
        String s = (String)cped.getSelectedItem();
        if (s == null) return null;
        try {
            return Integer.parseInt(s.split(" - ")[0].trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private void dodes() {
        Integer pid = curpid();
        if (pid == null) {
            JOptionPane.showMessageDialog(this, "No hay pedido listo");
            return;
        }
        String r = Wmssvc.despacho(ses.usr, pid.intValue(), guia.getText());
        if (!r.equals("OK")) {
            JOptionPane.showMessageDialog(this, r);
            return;
        }
        guia.setText("");
        rfr();
    }
}
