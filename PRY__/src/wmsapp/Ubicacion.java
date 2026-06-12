package wmsapp;

public class Ubicacion {
    public int id;
    public String cod;
    public String zona;
    public boolean bloq;
    public double cap;

    public Ubicacion(int id, String cod, String zona, boolean bloq, double cap) {
        this.id = id;
        this.cod = cod;
        this.zona = zona;
        this.bloq = bloq;
        this.cap = cap;
    }
}
