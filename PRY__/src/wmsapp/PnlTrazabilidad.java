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
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;

public class PnlTrazabilidad extends Basepnl {
    private DefaultTableModel mmov;
    private JTable tmov;

    private JComboBox<String> cpro, clot;
    private JTextField ref;

    public PnlTrazabilidad(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Consultar trazabilidad");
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
        JLabel l3 = new JLabel("Ref");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        ref = new JTextField(10);
        Uiutil.fld(ref, 14);
        top.add(ref, c);

        c.gridx++;
        JButton b = new JButton("Filtrar");
        Uiutil.btn(b, 14);
        top.add(b, c);

        c.gridx++;
        JButton a = new JButton("Ver todo");
        Uiutil.btn2(a, 14);
        top.add(a, c);

        add(top, BorderLayout.NORTH);

        mmov = new DefaultTableModel(new Object[]{"Id","Tip","Fec","Pro","Ubi","Lote","Cant","Ref"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tmov = new JTable(mmov);
        Uiutil.tbl(tmov);
        add(Uiutil.scr(tmov), BorderLayout.CENTER);

        b.addActionListener(e -> dof());
        a.addActionListener(e -> rfr());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        mp.addElement("");
        for (Producto x : Datastore.pro) mp.addElement(x.cod);
        cpro.setModel(mp);

        DefaultComboBoxModel<String> ml = new DefaultComboBoxModel<>();
        ml.addElement("");
        for (Lote x : Datastore.lot) ml.addElement(x.cod);
        clot.setModel(ml);

        fill("", "", "");
    }

    private void dof() {
        String cp = (String)cpro.getSelectedItem();
        String cl = (String)clot.getSelectedItem();
        String rf = ref.getText();
        fill(cp == null ? "" : cp.trim(), cl == null ? "" : cl.trim(), rf == null ? "" : rf.trim());
    }

    private void fill(String cp, String cl, String rf) {
        mmov.setRowCount(0);
        for (MovimientoInv m : Datastore.mov) {
            if (cp.length() > 0 && !m.pro.equals(cp)) continue;
            if (cl.length() > 0 && !m.lot.equals(cl)) continue;
            if (rf.length() > 0 && (m.ref == null || !m.ref.contains(rf))) continue;
            mmov.addRow(new Object[]{m.id, m.tip, m.fec.toString(), m.pro, m.ubi, m.lot, m.cant, m.ref});
        }
    }
}
