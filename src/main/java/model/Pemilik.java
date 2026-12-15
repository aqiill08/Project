package model;

public class Pemilik extends Pengguna {
    private boolean hakAksesPenuh = true;

    public Pemilik(String idPengguna, String nama, String username, String password) {
        super(idPengguna, nama, username, password, "Pemilik");
    }

    @Override
    public void bukaDashboard() {
        // Nantinya membuka JFrame FormPemilik (Kelola Barang, Barang Masuk, Laporan)
        new view.FormPemilik(this).setVisible(true);
    }

    public boolean isHakAksesPenuh() { return hakAksesPenuh; }
}