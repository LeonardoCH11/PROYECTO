package wmsapp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;

public class PnlAuditoria extends Basepnl {
    private DefaultTableModel ma;
    private JTable ta;

    public PnlAuditoria(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel t = new JLabel("Auditoria");
        Uiutil.lab(t, 22, Font.BOLD);
        top.add(t, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        ma = new DefaultTableModel(new Object[]{"Fec","Usr","Act","Det"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ta = new JTable(ma);
        Uiutil.tbl(ta);
        add(Uiutil.scr(ta), BorderLayout.CENTER);

        rfr();
    }

    public void rfr() {
        ma.setRowCount(0);
        for (Audit a : Datastore.aud) {
            ma.addRow(new Object[]{a.fec.toString(), a.usr, a.act, a.det});
        }
    }
}
