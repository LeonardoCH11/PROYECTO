package wmsapp;

public class Authsvc {
    public static Usuario login(String u, String p) {
        if (u == null || p == null) return null;
        String uu = u.trim();
        String pp = p.trim();
        for (Usuario x : Datastore.usr) {
            if (x.usr.equals(uu) && x.pwd.equals(pp)) {
                Datastore.addaud(x.usr, "LOGIN", "Ingreso al sistema");
                return x;
            }
        }
        return null;
    }
}
