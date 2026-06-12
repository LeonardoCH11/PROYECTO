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

public class PnlUsuarios extends Basepnl {
    private DefaultTableModel musr;
    private JTable tusr;

    private JTextField usr, pwd, nom;
    private JComboBox<String> rol;

    public PnlUsuarios(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);
        Uiutil.pad(top);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0; c.gridy = 0; c.anchor = GridBagConstraints.WEST;

        JLabel t = new JLabel("Usuarios y roles");
        Uiutil.lab(t, 22, Font.BOLD);
        c.gridwidth = 10;
        top.add(t, c);
        c.gridwidth = 1;

        c.gridy++;
        JLabel l1 = new JLabel("Usuario");
        Uiutil.lab(l1, 14, Font.BOLD);
        top.add(l1, c);

        c.gridx++;
        usr = new JTextField(10);
        Uiutil.fld(usr, 14);
        top.add(usr, c);

        c.gridx++;
        JLabel l2 = new JLabel("Clave");
        Uiutil.lab(l2, 14, Font.BOLD);
        top.add(l2, c);

        c.gridx++;
        pwd = new JTextField(10);
        Uiutil.fld(pwd, 14);
        top.add(pwd, c);

        c.gridx++;
        JLabel l3 = new JLabel("Nombre");
        Uiutil.lab(l3, 14, Font.BOLD);
        top.add(l3, c);

        c.gridx++;
        nom = new JTextField(12);
        Uiutil.fld(nom, 14);
        top.add(nom, c);

        c.gridx++;
        JLabel l4 = new JLabel("Rol");
        Uiutil.lab(l4, 14, Font.BOLD);
        top.add(l4, c);

        c.gridx++;
        rol = new JComboBox<>();
        rol.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(rol, c);

        c.gridx++;
        JButton badd = new JButton("Agregar");
        Uiutil.btn(badd, 14);
        top.add(badd, c);

        c.gridx++;
        JButton bdel = new JButton("Eliminar");
        Uiutil.btn2(bdel, 14);
        top.add(bdel, c);

        add(top, BorderLayout.NORTH);

        musr = new DefaultTableModel(new Object[]{"Id","Usr","Nom","Rol"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tusr = new JTable(musr);
        Uiutil.tbl(tusr);
        add(Uiutil.scr(tusr), BorderLayout.CENTER);

        badd.addActionListener(e -> addu());
        bdel.addActionListener(e -> delu());
        rfr();
    }

    public void rfr() {
        DefaultComboBoxModel<String> mr = new DefaultComboBoxModel<>();
        for (Rol x : Datastore.rol) mr.addElement(x.cod + " - " + x.nom);
        rol.setModel(mr);

        musr.setRowCount(0);
        for (Usuario x : Datastore.usr) {
            musr.addRow(new Object[]{x.id, x.usr, x.nom, x.rol});
        }
    }

    private void addu() {
        String u = usr.getText().trim();
        String p = pwd.getText().trim();
        String n = nom.getText().trim();
        String r = (String)rol.getSelectedItem();
        String rc = r == null ? "" : r.split(" - ")[0].trim();

        if (u.length() < 3 || p.length() < 3 || rc.length() == 0) {
            JOptionPane.showMessageDialog(this, "Dato invalido");
            return;
        }

        for (Usuario x : Datastore.usr) {
            if (x.usr.equals(u)) {
                JOptionPane.showMessageDialog(this, "Usuario ya existe");
                return;
            }
        }

        Datastore.usr.add(new Usuario(Datastore.nxtu(), u, p, n.length() == 0 ? u : n, rc));
        Datastore.addaud(ses.usr, "USR_ADD", "Usuario " + u);
        usr.setText(""); pwd.setText(""); nom.setText("");
        rfr();
    }

    private void delu() {
        int r = tusr.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione usuario");
            return;
        }
        int id = Integer.parseInt(tusr.getValueAt(r, 0).toString());
        if (id == ses.id) {
            JOptionPane.showMessageDialog(this, "No se puede");
            return;
        }
        Usuario rm = null;
        for (Usuario x : Datastore.usr) if (x.id == id) rm = x;
        if (rm != null) {
            Datastore.usr.remove(rm);
            Datastore.addaud(ses.usr, "USR_DEL", "Usuario " + rm.usr);
        }
        rfr();
    }
}
