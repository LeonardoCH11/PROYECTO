package wmsapp;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class Datastore {
    public static final List<Usuario> usr = new ArrayList<>();
    public static final List<Rol> rol = new ArrayList<>();
    public static final List<Permiso> per = new ArrayList<>();

    public static final List<Producto> pro = new ArrayList<>();
    public static final List<Lote> lot = new ArrayList<>();
    public static final List<Ubicacion> ubi = new ArrayList<>();
    public static final List<Stock> stk = new ArrayList<>();

    public static final List<Recepcion> rec = new ArrayList<>();
    public static final List<RecepcionDet> rdet = new ArrayList<>();
    public static final List<Incidencia> inc = new ArrayList<>();

    public static final List<Pedido> ped = new ArrayList<>();
    public static final List<PedidoDet> pdet = new ArrayList<>();
    public static final List<Despacho> des = new ArrayList<>();
    public static final List<Devolucion> dev = new ArrayList<>();

    public static final List<MovimientoInv> mov = new ArrayList<>();
    public static final List<Audit> aud = new ArrayList<>();

    private static int idu = 1, idr = 1, idp = 1, idd = 1, idv = 1, idm = 1, idi = 1, idl = 1, idub = 1, idst = 1;

    public static synchronized int nxtu() { return idu++; }
    public static synchronized int nxtr() { return idr++; }
    public static synchronized int nxtp() { return idp++; }
    public static synchronized int nxtd() { return idd++; }
    public static synchronized int nxtv() { return idv++; }
    public static synchronized int nxtm() { return idm++; }
    public static synchronized int nxti() { return idi++; }
    public static synchronized int nxtl() { return idl++; }
    public static synchronized int nxtub() { return idub++; }
    public static synchronized int nxtst() { return idst++; }

    public static void init() {
        rol.clear(); per.clear(); usr.clear();
        pro.clear(); lot.clear(); ubi.clear(); stk.clear();
        rec.clear(); rdet.clear(); inc.clear();
        ped.clear(); pdet.clear(); des.clear(); dev.clear();
        mov.clear(); aud.clear();

        rol.add(new Rol("admin", "Administrador"));
        rol.add(new Rol("sup", "Supervisor"));
        rol.add(new Rol("ope", "Operario"));
        rol.add(new Rol("cli", "CoordCliente"));

        per.add(new Permiso("dash", "Dashboard"));
        per.add(new Permiso("rec", "Recepcion"));
        per.add(new Permiso("ubi", "Ubicacion"));
        per.add(new Permiso("pic", "Picking"));
        per.add(new Permiso("des", "Despacho"));
        per.add(new Permiso("dev", "Devolucion"));
        per.add(new Permiso("trz", "Trazabilidad"));
        per.add(new Permiso("kpi", "Kpi"));
        per.add(new Permiso("usr", "Usuarios"));

        usr.add(new Usuario(nxtu(), "admin", "admin123", "Administrador", "admin"));
        usr.add(new Usuario(nxtu(), "super", "super123", "Supervisor", "sup"));
        usr.add(new Usuario(nxtu(), "oper", "oper123", "Operario", "ope"));
        usr.add(new Usuario(nxtu(), "coord", "coord123", "Coordinador", "cli"));

        pro.add(new Producto("P001", "Galleta", "UND"));
        pro.add(new Producto("P002", "Atun", "UND"));
        pro.add(new Producto("P003", "Cemento", "BOL"));
        pro.add(new Producto("P004", "Cable", "MTR"));

        lot.add(new Lote(nxtl(), "L2408A", "2026-12-30"));
        lot.add(new Lote(nxtl(), "L2408B", "2026-11-15"));
        lot.add(new Lote(nxtl(), "S0009", ""));
        lot.add(new Lote(nxtl(), "S0010", ""));

        ubi.add(new Ubicacion(nxtub(), "A-01-01", "A", false, 1000));
        ubi.add(new Ubicacion(nxtub(), "A-01-02", "A", false, 1000));
        ubi.add(new Ubicacion(nxtub(), "B-02-01", "B", false, 600));
        ubi.add(new Ubicacion(nxtub(), "Q-00-01", "Q", true, 0));

        updstk("P001", "A-01-01", "L2408A", 150);
        updstk("P002", "A-01-02", "L2408B", 80);
        updstk("P003", "B-02-01", "S0009", 40);

        Pedido p = new Pedido(nxtp(), "PED-1001", "LIBERADO");
        ped.add(p);
        pdet.add(new PedidoDet(p.id, "P001", 30, 0));
        pdet.add(new PedidoDet(p.id, "P002", 10, 0));

        addaud("sys", "INIT", "Carga de datos inicial");
        mov.add(new MovimientoInv(nxtm(), "INIT", LocalDateTime.now(), "P001", "A-01-01", "L2408A", 150, "INIT"));
        mov.add(new MovimientoInv(nxtm(), "INIT", LocalDateTime.now(), "P002", "A-01-02", "L2408B", 80, "INIT"));
        mov.add(new MovimientoInv(nxtm(), "INIT", LocalDateTime.now(), "P003", "B-02-01", "S0009", 40, "INIT"));
    }

    public static void addaud(String u, String act, String det) {
        aud.add(new Audit(LocalDateTime.now(), u, act, det));
    }

    public static Producto getpro(String cod) {
        for (Producto x : pro) if (x.cod.equals(cod)) return x;
        return null;
    }

    public static Lote getlot(String cl) {
        for (Lote x : lot) if (x.cod.equals(cl)) return x;
        return null;
    }

    public static Ubicacion getubi(String cu) {
        for (Ubicacion x : ubi) if (x.cod.equals(cu)) return x;
        return null;
    }

    public static Stock getstk(String cp, String cu, String cl) {
        for (Stock x : stk) {
            if (x.pro.equals(cp) && x.ubi.equals(cu) && x.lot.equals(cl)) return x;
        }
        return null;
    }

    public static void updstk(String cp, String cu, String cl, double cant) {
        Stock s = getstk(cp, cu, cl);
        if (s == null) {
            stk.add(new Stock(nxtst(), cp, cu, cl, cant));
        } else {
            s.cant = cant;
        }
    }

    public static double sumstk(String cp) {
        double t = 0;
        for (Stock s : stk) if (s.pro.equals(cp)) t += s.cant;
        return t;
    }
}
