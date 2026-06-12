package wmsapp;

public class Usuario {
    public int id;
    public String usr;
    public String pwd;
    public String nom;
    public String rol;

    public Usuario(int id, String usr, String pwd, String nom, String rol) {
        this.id = id;
        this.usr = usr;
        this.pwd = pwd;
        this.nom = nom;
        this.rol = rol;
    }
}
