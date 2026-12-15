package model;

import java.util.Date;

public class BarangMasuk {
    private String idMasuk;
    private Barang barang;
    private int jumlah;
    private Date tanggalMasuk;

    public BarangMasuk(String idMasuk, Barang barang, int jumlah, Date tanggalMasuk) {
        this.idMasuk = idMasuk;
        this.barang = barang;
        this.jumlah = jumlah;
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getIdMasuk() { return idMasuk; }
    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public Date getTanggalMasuk() { return tanggalMasuk; }
}