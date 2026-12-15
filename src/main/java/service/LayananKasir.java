package service;

import config.KoneksiDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Barang;
import model.DetailTransaksi;
import model.Transaksi;

public class LayananKasir {

    // Ambil semua data barang dari database
    public List<Barang> getSemuaBarang() {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang ORDER BY nama_barang ASC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Barang(
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getDouble("harga"),
                    rs.getInt("stok")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error ambil barang: " + e.getMessage());
        }
        return list;
    }

    // Generate ID Transaksi otomatis (contoh: TRX-1733501234)
    public String generateIdTransaksi() {
        return "TRX-" + (System.currentTimeMillis() / 1000);
    }

    // Simpan Transaksi, Detail Transaksi, dan Kurangi Stok sekaligus
    public boolean prosesSimpanTransaksi(Transaksi trx) {
        String sqlTrx = "INSERT INTO transaksi (id_transaksi, id_kasir, tanggal, metode_bayar, total_bayar, nominal_bayar, kembalian) VALUES (?, ?, NOW(), ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, kode_barang, jumlah, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE kode_barang = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi database

            // 1. Simpan Header Transaksi
            try (PreparedStatement psTrx = conn.prepareStatement(sqlTrx)) {
                psTrx.setString(1, trx.getIdTransaksi());
                psTrx.setString(2, trx.getKasir().getIdPengguna());
                psTrx.setString(3, trx.getMetodeBayar().getNamaMetode());
                psTrx.setDouble(4, trx.getTotalBayar());
                psTrx.setDouble(5, trx.getNominalBayar());
                psTrx.setDouble(6, trx.getKembalian());
                psTrx.executeUpdate();
            }

            // 2. Simpan Detail & Kurangi Stok Barang
            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                
                for (DetailTransaksi d : trx.getDetailList()) {
                    // Insert detail
                    psDet.setString(1, trx.getIdTransaksi());
                    psDet.setString(2, d.getBarang().getKodeBarang());
                    psDet.setInt(3, d.getJumlah());
                    psDet.setDouble(4, d.getHargaSatuan());
                    psDet.setDouble(5, d.hitungSubtotal());
                    psDet.executeUpdate();

                    // Kurangi stok
                    psStok.setInt(1, d.getJumlah());
                    psStok.setString(2, d.getBarang().getKodeBarang());
                    psStok.setInt(3, d.getJumlah());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk " + d.getBarang().getNamaBarang());
                    }
                }
            }

            conn.commit(); // Permanenkan perubahan ke MySQL
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Gagal simpan transaksi: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // Ambil Riwayat Transaksi untuk ditampilkan di tabel
    public List<Object[]> getRiwayatTransaksi() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.tanggal, p.nama AS nama_kasir, t.metode_bayar, t.total_bayar, t.nominal_bayar, t.kembalian " +
                     "FROM transaksi t JOIN pengguna p ON t.id_kasir = p.id_pengguna ORDER BY t.tanggal DESC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("id_transaksi"),
                    rs.getString("tanggal"),
                    rs.getString("nama_kasir"),
                    rs.getString("metode_bayar"),
                    String.format("Rp%,.0f", rs.getDouble("total_bayar")),
                    String.format("Rp%,.0f", rs.getDouble("nominal_bayar")),
                    String.format("Rp%,.0f", rs.getDouble("kembalian"))
                });
            }
        } catch (SQLException e) {
            System.err.println("Error riwayat transaksi: " + e.getMessage());
        }
        return list;
    }
    
    // --- FITUR KHUSUS PEMILIK ---

    // UC-05: Tambah Data Barang Baru
    public boolean tambahBarang(Barang b) {
        String sql = "INSERT INTO barang (kode_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setDouble(3, b.getHarga());
            ps.setInt(4, b.getStok());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error tambah barang: " + e.getMessage());
            return false;
        }
    }

    // UC-06: Edit Data Barang
    public boolean editBarang(Barang b) {
        String sql = "UPDATE barang SET nama_barang = ?, harga = ?, stok = ? WHERE kode_barang = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getNamaBarang());
            ps.setDouble(2, b.getHarga());
            ps.setInt(3, b.getStok());
            ps.setString(4, b.getKodeBarang());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error edit barang: " + e.getMessage());
            return false;
        }
    }

    // UC-06: Hapus Data Barang
    public boolean hapusBarang(String kodeBarang) {
        String sql = "DELETE FROM barang WHERE kode_barang = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error hapus barang: " + e.getMessage());
            return false;
        }
    }

    // UC-08: Catat Barang Masuk & Tambah Stok Otomatis
    public boolean catatBarangMasuk(String idMasuk, String kodeBarang, int jumlah, String tanggalMasuk) {
        String sqlMasuk = "INSERT INTO barang_masuk (id_masuk, kode_barang, jumlah, tanggal_masuk) VALUES (?, ?, ?, ?)";
        String sqlStok = "UPDATE barang SET stok = stok + ? WHERE kode_barang = ?";
        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psMasuk = conn.prepareStatement(sqlMasuk)) {
                psMasuk.setString(1, idMasuk);
                psMasuk.setString(2, kodeBarang);
                psMasuk.setInt(3, jumlah);
                psMasuk.setString(4, tanggalMasuk); // Format: YYYY-MM-DD
                psMasuk.executeUpdate();
            }

            try (PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                psStok.setInt(1, jumlah);
                psStok.setString(2, kodeBarang);
                psStok.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            System.err.println("Error catat barang masuk: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    // UC-09: Riwayat Barang Masuk
    public List<Object[]> getRiwayatBarangMasuk() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT bm.id_masuk, bm.tanggal_masuk, bm.kode_barang, b.nama_barang, bm.jumlah " +
                     "FROM barang_masuk bm JOIN barang b ON bm.kode_barang = b.kode_barang ORDER BY bm.tanggal_masuk DESC";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("id_masuk"),
                    rs.getString("tanggal_masuk"),
                    rs.getString("kode_barang"),
                    rs.getString("nama_barang"),
                    rs.getInt("jumlah")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error riwayat barang masuk: " + e.getMessage());
        }
        return list;
    }

    // UC-07: Ringkasan Total Pendapatan & Jumlah Transaksi
    public double[] getRingkasanLaporan() {
        double[] hasil = new double[]{0, 0}; // [0] = jumlah transaksi, [1] = total pendapatan
        String sql = "SELECT COUNT(*) AS jml_trx, COALESCE(SUM(total_bayar), 0) AS total_pendapatan FROM transaksi";
        try (Connection conn = KoneksiDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                hasil[0] = rs.getInt("jml_trx");
                hasil[1] = rs.getDouble("total_pendapatan");
            }
        } catch (SQLException e) {
            System.err.println("Error ringkasan laporan: " + e.getMessage());
        }
        return hasil;
    }
}