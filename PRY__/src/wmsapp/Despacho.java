package wmsapp;

public class Despacho {
    public int id;
    public int pid;
    public String guia;
    public String fec;

    public Despacho(int id, int pid, String guia, String fec) {
        this.id = id;
        this.pid = pid;
        this.guia = guia;
        this.fec = fec;
    }
}
