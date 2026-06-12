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

public class PnlPicking extends Basepnl {
    private DefaultTableModel mped, mdet;
    private JTable tped, tdet;

    private JComboBox<String> cped, cpro;
    private JTextField cant;

    public PnlPicking(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Ejecutar picking");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 8;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("Pedido");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        cped = new JComboBox<>();
        cped.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cped, c);

        c.gridx++;
        JLabel l2 = new JLabel("Producto");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        cpro = new JComboBox<>();
        cpro.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(cpro, c);

        c.gridx++;
        JLabel l3 = new JLabel("Cant");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        cant = new JTextField(8);
        Uiutil.fld(cant, 14);
        top.add(cant, c);

        c.gridx++;
        JButton bok = new JButton("Confirmar");
        Uiutil.btn(bok, 14);
        top.add(bok, c);

        c.gridx++;
        JButton bnew = new JButton("Nuevo pedido");
        Uiutil.btn2(bnew, 14);
        top.add(bnew, c);

        add(top, BorderLayout.NORTH);

        mped = new DefaultTableModel(new Object[]{"Id","Cod","Est"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tped = new JTable(mped);
        Uiutil.tbl(tped);

        mdet = new DefaultTableModel(new Object[]{"Pid","Pro","Req","Pick"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tdet = new JTable(mdet);
        Uiutil.tbl(tdet);

        JPanel cen = new JPanel(new BorderLayout());
        cen.setBackground(Color.WHITE);
        cen.add(Uiutil.scr(tped), BorderLayout.CENTER);
        cen.add(Uiutil.scr(tdet), BorderLayout.SOUTH);
        add(cen, BorderLayout.CENTER);

        bok.addActionListener(e -> dopick());
        bnew.addActionListener(e -> doped());
        tped.getSelectionModel().addListSelectionListener(e -> syncpro());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mp = new DefaultComboBoxModel<>();
        for (Pedido x : Datastore.ped) mp.addElement(x.id + " - " + x.cod + " - " + x.est);
        cped.setModel(mp);

        mped.setRowCount(0);
        for (Pedido x : Datastore.ped) {
            mped.addRow(new Object[]{x.id, x.cod, x.est});
        }

        mdet.setRowCount(0);
        for (PedidoDet x : Datastore.pdet) {
            mdet.addRow(new Object[]{x.pid, x.pro, x.req, x.pic});
        }

        syncpro();
    }

    private void syncpro() {
        Integer pid = curpid();
        DefaultComboBoxModel<String> mx = new DefaultComboBoxModel<>();
        if (pid != null) {
            for (PedidoDet x : Datastore.pdet) {
                if (x.pid == pid.intValue()) {
                    Producto p = Datastore.getpro(x.pro);
                    String nm = p == null ? "" : p.nom;
                    mx.addElement(x.pro + " - " + nm);
                }
            }
        }
        cpro.setModel(mx);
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

    private void dopick() {
        Integer pid = curpid();
        if (pid == null) {
            JOptionPane.showMessageDialog(this, "Seleccione pedido");
            return;
        }
        String sp = (String)cpro.getSelectedItem();
        if (sp == null) {
            JOptionPane.showMessageDialog(this, "Seleccione producto");
            return;
        }
        String cp = sp.split(" - ")[0].trim();
        double ct = todbl(cant.getText());
        String r = Wmssvc.pick(ses.usr, pid.intValue(), cp, ct);
        if (!r.equals("OK")) {
            JOptionPane.showMessageDialog(this, r);
            return;
        }
        cant.setText("");
        rfr();
    }

    private void doped() {
        String cod = JOptionPane.showInputDialog(this, "Codigo pedido");
        if (cod == null) return;
        int id = Datastore.nxtp();
        Pedido p = new Pedido(id, cod.trim(), "LIBERADO");
        Datastore.ped.add(p);

        String it = JOptionPane.showInputDialog(this, "Items ejemplo: P001=5,P002=2");
        if (it != null && it.trim().length() > 0) {
            String[] a = it.split(",");
            for (String x : a) {
                String[] b = x.split("=");
                if (b.length == 2) {
                    String cp = b[0].trim();
                    double rq = todbl(b[1]);
                    if (rq > 0) Datastore.pdet.add(new PedidoDet(id, cp, rq, 0));
                }
            }
        }
        Datastore.addaud(ses.usr, "PED_ADD", "Pedido " + id);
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
