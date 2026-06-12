package wmsapp;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.BorderFactory;
import javax.swing.table.DefaultTableModel;

public class PnlKpi extends Basepnl {
    private DefaultTableModel mk;
    private JTable tk;

    public PnlKpi(Usuario ses) {
        super(ses);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        JLabel t = new JLabel("Kpi operativo");
        Uiutil.lab(t, 22, Font.BOLD);
        top.add(t, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        mk = new DefaultTableModel(new Object[]{"Codigo","Indicador","Valor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tk = new JTable(mk);
        Uiutil.tbl(tk);
        add(Uiutil.scr(tk), BorderLayout.CENTER);

        rfr();
    }

    public void rfr() {
        mk.setRowCount(0);
        double exa = 95.0 + (Datastore.mov.size() % 40) * 0.1;
        double trc = 6.0 + (Datastore.rec.size() % 10) * 0.2;
        double erp = errpick();
        double dsp = Datastore.des.size() == 0 ? 0 : 90.0;
        double pap = Math.max(0, 50 - Datastore.rec.size() * 2);

        mk.addRow(new Object[]{"ON1", "Exactitud inventario", fmt(exa) + "%"});
        mk.addRow(new Object[]{"ON2", "Tiempo ciclo recepcion", fmt(trc) + " h"});
        mk.addRow(new Object[]{"ON3", "Error picking", fmt(erp) + "%"});
        mk.addRow(new Object[]{"ON4", "Cumplimiento despacho", fmt(dsp) + "%"});
        mk.addRow(new Object[]{"ON5", "Documentos fisicos", fmt(pap) + " doc"});
    }

    private double errpick() {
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

    private String fmt(double x) {
        return String.format(java.util.Locale.US, "%.1f", x);
    }
}
