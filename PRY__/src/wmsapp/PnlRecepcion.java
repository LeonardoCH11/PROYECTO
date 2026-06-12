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

public class PnlRecepcion extends Basepnl {
    private DefaultTableModel mrec;
    private JTable trec;

    private DefaultTableModel mdet;
    private JTable tdet;

    private JTextField oc, asn, cant;
    private JComboBox<String> cpro, clot;

    public PnlRecepcion(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Registrar recepcion");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 6;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("OC");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        oc = new JTextField(10);
        Uiutil.fld(oc, 14);
        top.add(oc, c);

        c.gridx++;
        JLabel l2 = new JLabel("ASN");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        asn = new JTextField(10);
        Uiutil.fld(asn, 14);
        top.add(asn, c);

        c.gridx++;
        JButton badd = new JButton("Crear");
        Uiutil.btn(badd, 14);
        top.add(badd, c);

        c.gridx++;
        JButton bval = new JButton("Validar");
        Uiutil.btn(bval, 14);
        top.add(bval, c);

        c.gridx = 0; c.gridy++;
        JLabel l3 = new JLabel("Producto");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        cpro = new JComboBox<>();
        cpro.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cpro, c);

        c.gridx++;
        JLabel l4 = new JLabel("Lote");
        Uiutil.lab(l4, 14, Font.BOLD);
        top.add(l4, c);

        c.gridx++;
        clot = new JComboBox<>();
        clot.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(clot, c);

        c.gridx++;
        JLabel l5 = new JLabel("Cant");
        Uiutil.lab(l5, 14, Font.BOLD);
        top.add(l5, c);

        c.gridx++;
        cant = new JTextField(8);
        Uiutil.fld(cant, 14);
        top.add(cant, c);

        c.gridx = 0; c.gridy++;
        JButton bdet = new JButton("Agregar item");
        Uiutil.btn2(bdet, 14);
        top.add(bdet, c);

        c.gridx++;
        JButton binc = new JButton("Incidencia");
        Uiutil.btn2(binc, 14);
        top.add(binc, c);

        add(top, BorderLayout.NORTH);

        mrec = new DefaultTableModel(new Object[]{"Id","OC","ASN","Fec","Est"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        trec = new JTable(mrec);
        Uiutil.tbl(trec);

        mdet = new DefaultTableModel(new Object[]{"Rid","Pro","Lote","Cant"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tdet = new JTable(mdet);
        Uiutil.tbl(tdet);

        JPanel cen = new JPanel(new BorderLayout());
        cen.setBackground(Color.WHITE);
        cen.add(Uiutil.scr(trec), BorderLayout.CENTER);
        cen.add(Uiutil.scr(tdet), BorderLayout.SOUTH);

        add(cen, BorderLayout.CENTER);

        badd.addActionListener(e -> addrec());
        bdet.addActionListener(e -> additem());
        bval.addActionListener(e -> valrec());
        binc.addActionListener(e -> addinc());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        for (Producto x : Datastore.pro) mp.addElement(x.cod + " - " + x.nom);
        cpro.setModel(mp);

        DefaultComboBoxModel<String> ml = new DefaultComboBoxModel<>();
        for (Lote x : Datastore.lot) ml.addElement(x.cod);
        clot.setModel(ml);

        mrec.setRowCount(0);
        for (Recepcion r : Datastore.rec) {
            mrec.addRow(new Object[]{r.id, r.oc, r.asn, r.fec, r.est});
        }

        mdet.setRowCount(0);
        for (RecepcionDet d : Datastore.rdet) {
            mdet.addRow(new Object[]{d.rid, d.pro, d.lot, d.cant});
        }
    }

    private void addrec() {
        Recepcion r = Wmssvc.addrec(ses.usr, oc.getText(), asn.getText());
        oc.setText(""); asn.setText("");
        rfr();
        selrec(r.id);
    }

    private void selrec(int rid) {
        for (int i = 0; i < trec.getRowCount(); i++) {
            int id = Integer.parseInt(trec.getValueAt(i, 0).toString());
            if (id == rid) {
                trec.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private int currec() {
        int r = trec.getSelectedRow();
        if (r < 0) return -1;
        return Integer.parseInt(trec.getValueAt(r, 0).toString());
    }

    private void additem() {
        int rid = currec();
        if (rid < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione recepcion");
            return;
        }
        String sp = (String)cpro.getSelectedItem();
        String cp = sp == null ? "" : sp.split(" - ")[0].trim();
        String cl = (String)clot.getSelectedItem();
        double ct = todbl(cant.getText());
        if (cp.length() == 0 || cl == null || ct <= 0) {
            JOptionPane.showMessageDialog(this, "Dato invalido");
            return;
        }
        Wmssvc.addrdet(ses.usr, rid, cp, cl, ct);
        cant.setText("");
        rfr();
    }

    private void valrec() {
        int rid = currec();
        if (rid < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione recepcion");
            return;
        }
        Wmssvc.setrecest(ses.usr, rid, "VALIDADA");
        rfr();
    }

    private void addinc() {
        int rid = currec();
        if (rid < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione recepcion");
            return;
        }
        String tip = JOptionPane.showInputDialog(this, "Tipo: FALTANTE SOBRANTE DANO");
        if (tip == null) return;
        String det = JOptionPane.showInputDialog(this, "Detalle");
        if (det == null) det = "";
        Wmssvc.addinc(ses.usr, rid, tip, det);
        JOptionPane.showMessageDialog(this, "Incidencia creada");
    }

    private double todbl(String s) {
        try {
            return Double.parseDouble(s.trim().replace(",", "."));
        } catch (Exception ex) {
            return 0;
        }
    }
}
