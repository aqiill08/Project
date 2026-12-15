package model;

public class Kasir extends Pengguna {
    private String shift;

    public Kasir(String idPengguna, String nama, String username, String password, String shift) {
        super(idPengguna, nama, username, password, "Kasir");
        this.shift = shift;
    }

    @Override
    public void bukaDashboard() {
        new view.FormTransaksi(this).setVisible(true);
    }

    public String getShift() { return shift; }
}