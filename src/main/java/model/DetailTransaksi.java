package model;

public class DetailTransaksi {
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;

    public DetailTransaksi(Barang barang, int jumlah) {
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHarga();
    }

    public double hitungSubtotal() {
        return this.jumlah * this.hargaSatuan;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
}