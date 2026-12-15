package model;

public class MetodePembayaran {
    private String idMetode;
    private String namaMetode; // Tunai, QRIS, Transfer

    public MetodePembayaran(String idMetode, String namaMetode) {
        this.idMetode = idMetode;
        this.namaMetode = namaMetode;
    }

    // Validasi pembayaran sesuai skenario E2 (nominal tidak boleh kurang)
    public boolean validasiPembayaran(double total, double bayar) {
        if (namaMetode.equalsIgnoreCase("Tunai")) {
            return bayar >= total;
        }
        // Untuk QRIS dan Transfer, nominal diasumsikan pas sesuai total
        return bayar >= total;
    }

    public String getIdMetode() { return idMetode; }
    public String getNamaMetode() { return namaMetode; }
}