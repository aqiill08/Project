package model;

public class Barang {
    private String kodeBarang;
    private String namaBarang;
    private double harga;
    private int stok;

    public Barang(String kodeBarang, String namaBarang, double harga, int stok) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    // Validasi sesuai FR-05 agar stok tidak minus
    public boolean cekStokCukup(int jumlahBeli) {
        return jumlahBeli > 0 && this.stok >= jumlahBeli;
    }

    public void kurangiStok(int jumlahBeli) {
        if (cekStokCukup(jumlahBeli)) {
            this.stok -= jumlahBeli;
        } else {
            throw new IllegalArgumentException("Stok barang tidak mencukupi!");
        }
    }

    public void tambahStok(int jumlahMasuk) {
        if (jumlahMasuk > 0) {
            this.stok += jumlahMasuk;
        }
    }

    // Getter & Setter
    public String getKodeBarang() { return kodeBarang; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public int getStok() { return stok; }
}