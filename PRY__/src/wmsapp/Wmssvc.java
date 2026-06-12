package wmsapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Wmssvc {
    private static final DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static Recepcion addrec(String u, String oc, String asn) {
        int id = Datastore.nxtr();
        String f = LocalDateTime.now().format(df);
        Recepcion r = new Recepcion(id, safe(oc), safe(asn), f, "ABIERTA");
        Datastore.rec.add(r);
        Datastore.addaud(u, "REC_ADD", "Recepcion " + id);
        return r;
    }

    public static void addrdet(String u, int rid, String cp, String cl, double cant) {
        Datastore.rdet.add(new RecepcionDet(rid, cp, cl, cant));
        Datastore.mov.add(new MovimientoInv(Datastore.nxtm(), "REC", LocalDateTime.now(), cp, "", cl, cant, "REC-" + rid));
        Datastore.addaud(u, "REC_DET", "RecepcionDet " + rid + " " + cp + " " + cant);
    }

    public static void setrecest(String u, int rid, String est) {
        for (Recepcion r : Datastore.rec) {
            if (r.id == rid) {
                r.est = est;
                Datastore.addaud(u, "REC_EST", "Recepcion " + rid + " " + est);
                return;
            }
        }
    }

    public static void addinc(String u, int rid, String tip, String det) {
        Datastore.inc.add(new Incidencia(Datastore.nxti(), rid, safe(tip), safe(det), "ABIERTA"));
        Datastore.addaud(u, "INC_ADD", "Incidencia " + rid);
    }

    public static String ubicar(String u, String cp, String cu, String cl, double cant) {
        Ubicacion ub = Datastore.getubi(cu);
        if (ub == null) return "Ubicacion no existe";
        if (ub.bloq) return "Ubicacion bloqueada";
        if (cant <= 0) return "Cantidad invalida";
        double cap = ub.cap;
        double ocu = 0;
        for (Stock s : Datastore.stk) if (s.ubi.equals(cu)) ocu += s.cant;
        if (cap > 0 && ocu + cant > cap) return "Sin capacidad";
        Stock s = Datastore.getstk(cp, cu, cl);
        if (s == null) Datastore.stk.add(new Stock(Datastore.nxtst(), cp, cu, cl, cant));
        else s.cant += cant;

        Datastore.mov.add(new MovimientoInv(Datastore.nxtm(), "UBI", LocalDateTime.now(), cp, cu, cl, cant, "UBI"));
        Datastore.addaud(u, "UBI", "Ubicar " + cp + " " + cant + " " + cu);
        return "OK";
    }

    public static String pick(String u, int pid, String cp, double cant) {
        if (cant <= 0) return "Cantidad invalida";
        Pedido p = null;
        for (Pedido x : Datastore.ped) if (x.id == pid) p = x;
        if (p == null) return "Pedido no existe";
        if (!p.est.equals("LIBERADO") && !p.est.equals("PICKING")) return "Estado no permite";
        PedidoDet pd = null;
        for (PedidoDet x : Datastore.pdet) if (x.pid == pid && x.pro.equals(cp)) pd = x;
        if (pd == null) return "Item no existe";
        if (pd.pic + cant > pd.req) return "Excede requerido";

        double disp = Datastore.sumstk(cp);
        if (disp < cant) return "Sin stock";

        double falta = cant;
        for (Stock s : Datastore.stk) {
            if (!s.pro.equals(cp)) continue;
            if (s.cant <= 0) continue;
            double t = s.cant >= falta ? falta : s.cant;
            s.cant -= t;
            falta -= t;
            Datastore.mov.add(new MovimientoInv(Datastore.nxtm(), "PICK", LocalDateTime.now(), cp, s.ubi, s.lot, -t, "PED-" + pid));
            if (falta <= 0) break;
        }

        pd.pic += cant;
        p.est = "PICKING";
        boolean fin = true;
        for (PedidoDet x : Datastore.pdet) if (x.pid == pid && x.pic < x.req) fin = false;
        if (fin) p.est = "PICK_OK";

        Datastore.addaud(u, "PICK", "Pedido " + pid + " " + cp + " " + cant);
        return "OK";
    }

    public static String despacho(String u, int pid, String guia) {
        Pedido p = null;
        for (Pedido x : Datastore.ped) if (x.id == pid) p = x;
        if (p == null) return "Pedido no existe";
        if (!p.est.equals("PICK_OK")) return "Pedido no listo";
        int id = Datastore.nxtd();
        String f = LocalDateTime.now().format(df);
        Datastore.des.add(new Despacho(id, pid, safe(guia), f));
        p.est = "DESPACHADO";
        Datastore.mov.add(new MovimientoInv(Datastore.nxtm(), "DES", LocalDateTime.now(), "", "", "", 0, "DES-" + id));
        Datastore.addaud(u, "DES", "Despacho " + id + " Pedido " + pid);
        return "OK";
    }

    public static String devol(String u, int did, String cp, String mot, String dec, double cant, String cu, String cl) {
        if (cant <= 0) return "Cantidad invalida";
        Despacho d = null;
        for (Despacho x : Datastore.des) if (x.id == did) d = x;
        if (d == null) return "Despacho no existe";
        int id = Datastore.nxtv();
        Datastore.dev.add(new Devolucion(id, did, cp, safe(mot), safe(dec), cant));
        if (dec.equals("REUBICAR")) {
            String r = ubicar(u, cp, cu, cl, cant);
            if (!r.equals("OK")) return r;
        } else {
            Datastore.mov.add(new MovimientoInv(Datastore.nxtm(), "DEV", LocalDateTime.now(), cp, "Q-00-01", cl, cant, "DEV-" + id));
        }
        Datastore.addaud(u, "DEV", "Devolucion " + id + " Despacho " + did);
        return "OK";
    }

    public static String safe(String s) {
        if (s == null) return "";
        return s.trim();
    }
}
