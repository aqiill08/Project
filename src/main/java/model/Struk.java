package model;

import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

public class Struk {
    private String noStruk;
    private Transaksi transaksi;
    private Date waktuTampil;

    public Struk(String noStruk, Transaksi transaksi) {
        this.noStruk = noStruk;
        this.transaksi = transaksi;
        this.waktuTampil = new Date();
    }

    public String generateStruk() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            RAFLY JAYA BAN              \n");
        sb.append("    Penjualan Ban & Produk Kendaraan    \n");
        sb.append("========================================\n");
        sb.append("No Struk : ").append(noStruk).append("\n");
        sb.append("ID Trans : ").append(transaksi.getIdTransaksi()).append("\n");
        sb.append("Tanggal  : ").append(sdf.format(waktuTampil)).append("\n");
        sb.append("Kasir    : ").append(transaksi.getKasir().getNama()).append("\n");
        sb.append("----------------------------------------\n");

        for (DetailTransaksi d : transaksi.getDetailList()) {
            sb.append(d.getBarang().getNamaBarang()).append("\n");
            sb.append(String.format("  %d x Rp%,.0f = Rp%,.0f\n", 
                d.getJumlah(), d.getHargaSatuan(), d.hitungSubtotal()));
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total     : Rp%,.0f\n", transaksi.getTotalBayar()));
        sb.append("Metode    : ").append(transaksi.getMetodeBayar().getNamaMetode()).append("\n");
        sb.append(String.format("Bayar     : Rp%,.0f\n", transaksi.getNominalBayar()));
        sb.append(String.format("Kembalian : Rp%,.0f\n", transaksi.getKembalian()));
        sb.append("========================================\n");
        sb.append("      Terima Kasih Atas Kunjungan       \n");
        sb.append("========================================\n");
        return sb.toString();
    }

    public void tampilkan() {
        JTextArea areaStruk = new JTextArea(generateStruk());
        areaStruk.setEditable(false);
        areaStruk.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JOptionPane.showMessageDialog(null, areaStruk, "Struk Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }
}