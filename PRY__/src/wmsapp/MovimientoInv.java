package wmsapp;

import java.time.LocalDateTime;

public class MovimientoInv {
    public int id;
    public String tip;
    public LocalDateTime fec;
    public String pro;
    public String ubi;
    public String lot;
    public double cant;
    public String ref;

    public MovimientoInv(int id, String tip, LocalDateTime fec, String pro, String ubi, String lot, double cant, String ref) {
        this.id = id;
        this.tip = tip;
        this.fec = fec;
        this.pro = pro;
        this.ubi = ubi;
        this.lot = lot;
        this.cant = cant;
        this.ref = ref;
    }
}
