package model;

public abstract class Pengguna {
    protected String idPengguna;
    protected String nama;
    protected String username;
    protected String password;
    protected String peran;

    public Pengguna(String idPengguna, String nama, String username, String password, String peran) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.peran = peran;
    }

    // Polymorphism: Method abstrak yang wajib di-override oleh Kasir & Pemilik
    public abstract void bukaDashboard();

    public String getIdPengguna() { return idPengguna; }
    public String getNama() { return nama; }
    public String getPeran() { return peran; }
}