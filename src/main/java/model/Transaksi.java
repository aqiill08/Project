package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Transaksi {
    private String idTransaksi;
    private Kasir kasir;
    private Date tanggal;
    private List<DetailTransaksi> detailList;
    private MetodePembayaran metodeBayar;
    private double totalBayar;
    private double nominalBayar;
    private double kembalian;

    public Transaksi(String idTransaksi, Kasir kasir) {
        this.idTransaksi = idTransaksi;
        this.kasir = kasir;
        this.tanggal = new Date();
        this.detailList = new ArrayList<>(); // Composition: list dibuat bersama Transaksi
    }

    public void tambahDetail(DetailTransaksi detail) {
        this.detailList.add(detail);
        hitungTotal();
    }

    public double hitungTotal() {
        double total = 0;
        for (DetailTransaksi d : detailList) {
            total += d.hitungSubtotal();
        }
        this.totalBayar = total;
        return this.totalBayar;
    }

    public double hitungKembalian(double bayar) {
        this.nominalBayar = bayar;
        if (metodeBayar != null && metodeBayar.getNamaMetode().equalsIgnoreCase("Tunai")) {
            this.kembalian = bayar - this.totalBayar;
        } else {
            this.kembalian = 0;
        }
        return this.kembalian;
    }

    // Getter & Setter
    public String getIdTransaksi() { return idTransaksi; }
    public Kasir getKasir() { return kasir; }
    public Date getTanggal() { return tanggal; }
    public List<DetailTransaksi> getDetailList() { return detailList; }
    public MetodePembayaran getMetodeBayar() { return metodeBayar; }
    public void setMetodeBayar(MetodePembayaran metodeBayar) { this.metodeBayar = metodeBayar; }
    public double getTotalBayar() { return totalBayar; }
    public double getNominalBayar() { return nominalBayar; }
    public double getKembalian() { return kembalian; }
}