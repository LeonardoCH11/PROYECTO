package wmsapp;

public class Stock {
    public int id;
    public String pro;
    public String ubi;
    public String lot;
    public double cant;

    public Stock(int id, String pro, String ubi, String lot, double cant) {
        this.id = id;
        this.pro = pro;
        this.ubi = ubi;
        this.lot = lot;
        this.cant = cant;
    }
}
