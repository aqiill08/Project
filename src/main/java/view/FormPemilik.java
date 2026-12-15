package view;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.Pemilik;
import service.LayananKasir;
import view.GlassUI.*;
import static view.GlassUI.*;

public class FormPemilik extends JFrame {

    private Pemilik pemilikAktif;
    private LayananKasir layanan;
    private List<Barang> daftarBarang;

    private GlassTextField txtKode, txtNama, txtHarga, txtStok;
    private JTable tblBarang;
    private DefaultTableModel modelBarang;

    private JComboBox<String> cmbBarangMasuk;
    private GlassTextField txtJumlahMasuk, txtTanggalMasuk;
    private JTable tblBarangMasuk;
    private DefaultTableModel modelBarangMasuk;

    private JLabel lblTotalTransaksi, lblTotalPendapatan, lblTotalProduk;
    private JTable tblLaporanTrx;
    private DefaultTableModel modelLaporanTrx;

    public FormPemilik(Pemilik pemilik) {
        this.pemilikAktif = pemilik;
        this.layanan = new LayananKasir();

        setTitle("Rafly Jaya Ban - Admin Pemilik Liquid Glass");
        setSize(1020, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        LiquidBackgroundPanel bg = new LiquidBackgroundPanel(new BorderLayout(12, 12));
        bg.setBorder(new EmptyBorder(14, 16, 16, 16));
        setContentPane(bg);

        // --- HEADER GLASS BAR ---
        GlassPanel header = new GlassPanel(new BorderLayout(), 20);
        header.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel lblBrand = createLabel("RAFLY JAYA BAN  |  ADMIN PEMILIK", 16, true, Color.WHITE);

        JPanel panelUser = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelUser.setOpaque(false);
        JLabel lblUser = createLabel("Pemilik: " + pemilik.getNama(), 13, false, new Color(226, 232, 240));

        GlassButton btnLogout = new GlassButton("Logout", new Color(239, 68, 68));
        btnLogout.setPreferredSize(new Dimension(90, 32));
        btnLogout.addActionListener(e -> {
            new FormLogin().setVisible(true);
            this.dispose();
        });

        panelUser.add(lblUser);
        panelUser.add(btnLogout);
        header.add(lblBrand, BorderLayout.WEST);
        header.add(panelUser, BorderLayout.EAST);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        styleGlassTabs(tabbedPane);
        tabbedPane.setOpaque(false);
        tabbedPane.addTab("  Kelola Data Barang  ", buatPanelBarang());
        tabbedPane.addTab("  Barang Masuk (Restock)  ", buatPanelBarangMasuk());
        tabbedPane.addTab("  Laporan Penjualan  ", buatPanelLaporan());

        bg.add(header, BorderLayout.NORTH);
        bg.add(tabbedPane, BorderLayout.CENTER);

        muatSemuaData();
    }

    private JPanel buatPanelBarang() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        GlassPanel cardForm = new GlassPanel(null, 22);
        cardForm.setPreferredSize(new Dimension(950, 148));

        cardForm.add(createLabel("Kode Barang", 12, true, new Color(226, 232, 240))).setBounds(20, 14, 150, 20);
        txtKode = new GlassTextField();
        txtKode.setBounds(20, 38, 160, 36);
        cardForm.add(txtKode);

        cardForm.add(createLabel("Nama Barang / Ukuran Ban", 12, true, new Color(226, 232, 240))).setBounds(200, 14, 250, 20);
        txtNama = new GlassTextField();
        txtNama.setBounds(200, 38, 340, 36);
        cardForm.add(txtNama);

        cardForm.add(createLabel("Harga Jual (Rp)", 12, true, new Color(226, 232, 240))).setBounds(560, 14, 150, 20);
        txtHarga = new GlassTextField();
        txtHarga.setBounds(560, 38, 180, 36);
        cardForm.add(txtHarga);

        cardForm.add(createLabel("Stok", 12, true, new Color(226, 232, 240))).setBounds(760, 14, 100, 20);
        txtStok = new GlassTextField();
        txtStok.setBounds(760, 38, 140, 36);
        cardForm.add(txtStok);

        GlassButton btnSimpan = new GlassButton("+ Tambah Baru", new Color(16, 185, 129));
        btnSimpan.setBounds(20, 92, 145, 38);
        btnSimpan.addActionListener(e -> aksiTambahBarang());
        cardForm.add(btnSimpan);

        GlassButton btnEdit = new GlassButton("Simpan Edit", new Color(14, 165, 233));
        btnEdit.setBounds(178, 92, 145, 38);
        btnEdit.addActionListener(e -> aksiEditBarang());
        cardForm.add(btnEdit);

        GlassButton btnHapus = new GlassButton("Hapus", new Color(239, 68, 68));
        btnHapus.setBounds(336, 92, 115, 38);
        btnHapus.addActionListener(e -> aksiHapusBarang());
        cardForm.add(btnHapus);

        GlassButton btnReset = new GlassButton("Reset Form", new Color(100, 116, 139));
        btnReset.setBounds(464, 92, 120, 38);
        btnReset.addActionListener(e -> resetFormBarang());
        cardForm.add(btnReset);

        GlassPanel cardTable = new GlassPanel(new BorderLayout(), 22);
        cardTable.setBorder(new EmptyBorder(12, 12, 12, 12));

        modelBarang = new DefaultTableModel(new String[]{"Kode Barang", "Nama Barang", "Harga Jual", "Sisa Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblBarang = new JTable(modelBarang);
        JScrollPane scroll = new JScrollPane(tblBarang);
        styleGlassTable(tblBarang, scroll);
        tblBarang.getSelectionModel().addListSelectionListener(e -> pilihBarisBarang());

        cardTable.add(scroll, BorderLayout.CENTER);
        panel.add(cardForm, BorderLayout.NORTH);
        panel.add(cardTable, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelBarangMasuk() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        GlassPanel cardInput = new GlassPanel(null, 22);
        cardInput.setPreferredSize(new Dimension(950, 96));

        cardInput.add(createLabel("Pilih Produk", 12, true, new Color(226, 232, 240))).setBounds(20, 14, 200, 20);
        cmbBarangMasuk = new JComboBox<>();
        styleGlassComboBox(cmbBarangMasuk);
        cmbBarangMasuk.setBounds(20, 38, 320, 36);
        cardInput.add(cmbBarangMasuk);

        cardInput.add(createLabel("Jumlah Masuk", 12, true, new Color(226, 232, 240))).setBounds(360, 14, 120, 20);
        txtJumlahMasuk = new GlassTextField();
        txtJumlahMasuk.setBounds(360, 38, 130, 36);
        cardInput.add(txtJumlahMasuk);

        cardInput.add(createLabel("Tanggal Masuk (YYYY-MM-DD)", 12, true, new Color(226, 232, 240))).setBounds(510, 14, 200, 20);
        txtTanggalMasuk = new GlassTextField();
        txtTanggalMasuk.setText(LocalDate.now().toString());
        txtTanggalMasuk.setBounds(510, 38, 180, 36);
        cardInput.add(txtTanggalMasuk);

        GlassButton btnCatat = new GlassButton("+ Catat Stok Masuk", new Color(14, 165, 233));
        btnCatat.setBounds(710, 38, 190, 36);
        btnCatat.addActionListener(e -> aksiCatatBarangMasuk());
        cardInput.add(btnCatat);

        GlassPanel cardTable = new GlassPanel(new BorderLayout(), 22);
        cardTable.setBorder(new EmptyBorder(12, 12, 12, 12));

        modelBarangMasuk = new DefaultTableModel(new String[]{"ID Masuk", "Tanggal Masuk", "Kode Barang", "Nama Barang", "Jumlah Masuk"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblBarangMasuk = new JTable(modelBarangMasuk);
        JScrollPane scroll = new JScrollPane(tblBarangMasuk);
        styleGlassTable(tblBarangMasuk, scroll);

        cardTable.add(scroll, BorderLayout.CENTER);
        panel.add(cardInput, BorderLayout.NORTH);
        panel.add(cardTable, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelLaporan() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel gridCards = new JPanel(new GridLayout(1, 3, 15, 0));
        gridCards.setOpaque(false);
        gridCards.setPreferredSize(new Dimension(950, 98));

        lblTotalPendapatan = createLabel("Rp 0", 22, true, new Color(52, 211, 153));
        lblTotalTransaksi = createLabel("0 Transaksi", 22, true, new Color(125, 211, 252));
        lblTotalProduk = createLabel("0 Item", 22, true, new Color(251, 191, 36));

        gridCards.add(buatStatCard("TOTAL PENDAPATAN", lblTotalPendapatan));
        gridCards.add(buatStatCard("JUMLAH TRANSAKSI", lblTotalTransaksi));
        gridCards.add(buatStatCard("KATALOG PRODUK", lblTotalProduk));

        GlassPanel cardTable = new GlassPanel(new BorderLayout(10, 10), 22);
        cardTable.setBorder(new EmptyBorder(14, 14, 14, 14));

        modelLaporanTrx = new DefaultTableModel(new String[]{
            "ID Transaksi", "Tanggal", "Kasir", "Metode", "Total", "Bayar", "Kembalian"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLaporanTrx = new JTable(modelLaporanTrx);
        JScrollPane scroll = new JScrollPane(tblLaporanTrx);
        styleGlassTable(tblLaporanTrx, scroll);

        GlassButton btnRefresh = new GlassButton("Refresh Data Laporan", new Color(14, 165, 233));
        btnRefresh.setPreferredSize(new Dimension(220, 38));
        btnRefresh.addActionListener(e -> muatSemuaData());

        cardTable.add(scroll, BorderLayout.CENTER);
        cardTable.add(btnRefresh, BorderLayout.SOUTH);

        panel.add(gridCards, BorderLayout.NORTH);
        panel.add(cardTable, BorderLayout.CENTER);
        return panel;
    }

    private GlassPanel buatStatCard(String judul, JLabel lblNilai) {
        GlassPanel card = new GlassPanel(new BorderLayout(), 20);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel lblTitle = createLabel(judul, 11, true, new Color(203, 213, 225));
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblNilai, BorderLayout.SOUTH);
        return card;
    }

    private void muatSemuaData() {
        daftarBarang = layanan.getSemuaBarang();
        modelBarang.setRowCount(0);
        cmbBarangMasuk.removeAllItems();

        for (Barang b : daftarBarang) {
            modelBarang.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                String.format("%.0f", b.getHarga()),
                b.getStok()
            });
            cmbBarangMasuk.addItem(b.getKodeBarang() + " - " + b.getNamaBarang());
        }

        modelBarangMasuk.setRowCount(0);
        for (Object[] row : layanan.getRiwayatBarangMasuk()) {
            modelBarangMasuk.addRow(row);
        }

        modelLaporanTrx.setRowCount(0);
        for (Object[] row : layanan.getRiwayatTransaksi()) {
            modelLaporanTrx.addRow(row);
        }
        double[] ringkasan = layanan.getRingkasanLaporan();
        lblTotalTransaksi.setText((int) ringkasan[0] + " Transaksi");
        lblTotalPendapatan.setText(String.format("Rp %,.0f", ringkasan[1]));
        lblTotalProduk.setText(daftarBarang.size() + " Jenis Barang");
    }

    private void pilihBarisBarang() {
        int row = tblBarang.getSelectedRow();
        if (row >= 0) {
            txtKode.setText(modelBarang.getValueAt(row, 0).toString());
            txtKode.setEditable(false);
            txtNama.setText(modelBarang.getValueAt(row, 1).toString());
            txtHarga.setText(modelBarang.getValueAt(row, 2).toString());
            txtStok.setText(modelBarang.getValueAt(row, 3).toString());
        }
    }

    private void resetFormBarang() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tblBarang.clearSelection();
    }

    private void aksiTambahBarang() {
        try {
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            double harga = Double.parseDouble(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());

            if (kode.isEmpty() || nama.isEmpty() || harga < 0 || stok < 0) {
                JOptionPane.showMessageDialog(this, "Data barang tidak boleh kosong atau negatif!");
                return;
            }

            if (layanan.tambahBarang(new Barang(kode, nama, harga, stok))) {
                JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan!");
                resetFormBarang();
                muatSemuaData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah barang (Kode mungkin sudah dipakai)!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Input Salah", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiEditBarang() {
        try {
            String kode = txtKode.getText().trim();
            String nama = txtNama.getText().trim();
            double harga = Double.parseDouble(txtHarga.getText().trim());
            int stok = Integer.parseInt(txtStok.getText().trim());

            if (layanan.editBarang(new Barang(kode, nama, harga, stok))) {
                JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui!");
                resetFormBarang();
                muatSemuaData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengubah data barang!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Input Salah", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusBarang() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel yang ingin dihapus!");
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus barang " + kode + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            if (layanan.hapusBarang(kode)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus!");
                resetFormBarang();
                muatSemuaData();
            } else {
                JOptionPane.showMessageDialog(this, "Barang gagal dihapus (mungkin sudah tercatat di riwayat transaksi)!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiCatatBarangMasuk() {
        int idx = cmbBarangMasuk.getSelectedIndex();
        if (idx < 0) return;

        try {
            Barang b = daftarBarang.get(idx);
            int jumlah = Integer.parseInt(txtJumlahMasuk.getText().trim());
            String tanggal = txtTanggalMasuk.getText().trim();

            if (jumlah <= 0 || tanggal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Jumlah harus > 0 dan tanggal wajib diisi!");
                return;
            }

            String idMasuk = "MSK-" + (System.currentTimeMillis() % 100000);
            if (layanan.catatBarangMasuk(idMasuk, b.getKodeBarang(), jumlah, tanggal)) {
                JOptionPane.showMessageDialog(this, "Barang masuk dicatat & stok otomatis bertambah!");
                txtJumlahMasuk.setText("");
                muatSemuaData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mencatat barang masuk (cek format tanggal YYYY-MM-DD)!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah masuk harus berupa angka!", "Input Salah", JOptionPane.WARNING_MESSAGE);
        }
    }
}