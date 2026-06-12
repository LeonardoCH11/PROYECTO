package wmsapp;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

public class FrmMain extends JFrame {
    private Usuario ses;
    private JPanel cards;
    private CardLayout lay;
    private JLabel tit;

    public FrmMain(Usuario ses) {
        this.ses = ses;
        setTitle("WMS Static");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(18, 18, 18));
        top.setBorder(new EmptyBorder(12, 16, 12, 16));
        tit = new JLabel("Dashboard");
        tit.setForeground(Color.WHITE);
        tit.setFont(Uiutil.fnt(18, Font.BOLD));
        JLabel us = new JLabel("Usuario: " + ses.usr + "  Rol: " + ses.rol);
        us.setForeground(new Color(210, 210, 210));
        us.setFont(Uiutil.fnt(14, Font.PLAIN));
        top.add(tit, BorderLayout.WEST);
        top.add(us, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel left = new JPanel(new GridLayout(0, 1, 0, 8));
        left.setBackground(new Color(245, 245, 245));
        left.setBorder(new EmptyBorder(16, 16, 16, 16));
        left.setPreferredSize(new Dimension(220, 10));

        JButton b0 = new JButton("Inicio");
        JButton b1 = new JButton("Recepcion");
        JButton b2 = new JButton("Ubicacion");
        JButton b3 = new JButton("Picking");
        JButton b4 = new JButton("Despacho");
        JButton b5 = new JButton("Devolucion");
        JButton b6 = new JButton("Trazabilidad");
        JButton b7 = new JButton("Kpi");
        JButton b8 = new JButton("Usuarios");
        JButton b9 = new JButton("Auditoria");
        JButton b10 = new JButton("Salir");

        Uiutil.btn2(b0, 14);
        Uiutil.btn2(b1, 14);
        Uiutil.btn2(b2, 14);
        Uiutil.btn2(b3, 14);
        Uiutil.btn2(b4, 14);
        Uiutil.btn2(b5, 14);
        Uiutil.btn2(b6, 14);
        Uiutil.btn2(b7, 14);
        Uiutil.btn2(b8, 14);
        Uiutil.btn2(b9, 14);
        Uiutil.btn2(b10, 14);

        left.add(b0);
        left.add(b1);
        left.add(b2);
        left.add(b3);
        left.add(b4);
        left.add(b5);
        left.add(b6);
        left.add(b7);
        left.add(b8);
        left.add(b9);
        left.add(b10);

        add(left, BorderLayout.WEST);

        lay = new CardLayout();
        cards = new JPanel(lay);

        PnlHome p0 = new PnlHome(ses);
        PnlRecepcion p1 = new PnlRecepcion(ses);
        PnlUbicacion p2 = new PnlUbicacion(ses);
        PnlPicking p3 = new PnlPicking(ses);
        PnlDespacho p4 = new PnlDespacho(ses);
        PnlDevolucion p5 = new PnlDevolucion(ses);
        PnlTrazabilidad p6 = new PnlTrazabilidad(ses);
        PnlKpi p7 = new PnlKpi(ses);
        PnlUsuarios p8 = new PnlUsuarios(ses);
        PnlAuditoria p9 = new PnlAuditoria(ses);

        cards.add(p0, "home");
        cards.add(p1, "rec");
        cards.add(p2, "ubi");
        cards.add(p3, "pic");
        cards.add(p4, "des");
        cards.add(p5, "dev");
        cards.add(p6, "trz");
        cards.add(p7, "kpi");
        cards.add(p8, "usr");
        cards.add(p9, "aud");

        add(cards, BorderLayout.CENTER);

        b0.addActionListener(e -> sh("home", "Inicio", p0));
        b1.addActionListener(e -> sh("rec", "Recepcion", p1));
        b2.addActionListener(e -> sh("ubi", "Ubicacion", p2));
        b3.addActionListener(e -> sh("pic", "Picking", p3));
        b4.addActionListener(e -> sh("des", "Despacho", p4));
        b5.addActionListener(e -> sh("dev", "Devolucion", p5));
        b6.addActionListener(e -> sh("trz", "Trazabilidad", p6));
        b7.addActionListener(e -> sh("kpi", "Kpi", p7));
        b8.addActionListener(e -> sh("usr", "Usuarios", p8));
        b9.addActionListener(e -> sh("aud", "Auditoria", p9));
        b10.addActionListener(e -> {
            Datastore.addaud(ses.usr, "LOGOUT", "Salida del sistema");
            FrmLogin l = new FrmLogin();
            l.setVisible(true);
            dispose();
        });
    }

    private void sh(String k, String t, Rfrsh r) {
        tit.setText(t);
        r.rfr();
        lay.show(cards, k);
    }
}
