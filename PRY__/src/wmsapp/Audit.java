package wmsapp;

import java.time.LocalDateTime;

public class Audit {
    public LocalDateTime fec;
    public String usr;
    public String act;
    public String det;

    public Audit(LocalDateTime fec, String usr, String act, String det) {
        this.fec = fec;
        this.usr = usr;
        this.act = act;
        this.det = det;
    }
}
