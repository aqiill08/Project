package view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.LayananKasir;
import view.GlassUI.*;
import static view.GlassUI.*;

public class FormTransaksi extends JFrame {

    private Kasir kasirAktif;
    private LayananKasir layanan;
    private Transaksi transaksiSaatIni;
    private List<Barang> daftarBarang;

    private JComboBox<String> cmbBarang, cmbMetodeBayar;
    private GlassTextField txtStokTersedia, txtHarga, txtJumlahBeli, txtNominalBayar, txtKembalian;
    private JLabel lblDisplayTotal;
    private JTable tblKeranjang, tblRiwayat;
    private DefaultTableModel modelKeranjang, modelRiwayat;

    public FormTransaksi(Kasir kasir) {
        this.kasirAktif = kasir;
        this.layanan = new LayananKasir();

        setTitle("Rafly Jaya Ban - Liquid Glass POS");
        setSize(1040, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        LiquidBackgroundPanel bg = new LiquidBackgroundPanel(new BorderLayout(12, 12));
        bg.setBorder(new EmptyBorder(14, 16, 16, 16));
        setContentPane(bg);

        // --- HEADER GLASS BAR ---
        GlassPanel header = new GlassPanel(new BorderLayout(), 20);
        header.setBorder(new EmptyBorder(10, 18, 10, 18));

        JLabel lblBrand = createLabel("RAFLY JAYA BAN  |  KASIR POS", 16, true, Color.WHITE);

        JPanel panelUser = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelUser.setOpaque(false);
        JLabel lblUser = createLabel("Kasir: " + kasir.getNama() + " (Shift " + kasir.getShift() + ")", 13, false, new Color(226, 232, 240));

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

        // --- TABBED PANE ---
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        styleGlassTabs(tabbedPane);
        tabbedPane.setOpaque(false);
        tabbedPane.addTab("  Transaksi Penjualan  ", buatPanelTransaksi());
        tabbedPane.addTab("  Riwayat Transaksi  ", buatPanelRiwayat());

        bg.add(header, BorderLayout.NORTH);
        bg.add(tabbedPane, BorderLayout.CENTER);

        mulaiTransaksiBaru();
        muatRiwayat();
    }

    private JPanel buatPanelTransaksi() {
        JPanel utama = new JPanel(new BorderLayout(15, 15));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(12, 0, 0, 0));

        // --- PANEL KIRI: KACA KERANJANG ---
        GlassPanel panelKiri = new GlassPanel(new BorderLayout(10, 12), 24);
        panelKiri.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel formPilih = new JPanel(null);
        formPilih.setPreferredSize(new Dimension(600, 118));
        formPilih.setOpaque(false);

        formPilih.add(createLabel("Pilih Produk / Ban", 12, true, new Color(226, 232, 240))).setBounds(0, 0, 200, 20);
        cmbBarang = new JComboBox<>();
        styleGlassComboBox(cmbBarang);
        cmbBarang.setBounds(0, 24, 290, 36);
        cmbBarang.addActionListener(e -> tampilkanDetailBarangTerpilih());
        formPilih.add(cmbBarang);

        formPilih.add(createLabel("Harga Satuan", 12, true, new Color(226, 232, 240))).setBounds(305, 0, 120, 20);
        txtHarga = new GlassTextField();
        txtHarga.setEditable(false);
        txtHarga.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtHarga.setBounds(305, 24, 145, 36);
        formPilih.add(txtHarga);

        formPilih.add(createLabel("Sisa Stok", 12, true, new Color(226, 232, 240))).setBounds(465, 0, 80, 20);
        txtStokTersedia = new GlassTextField();
        txtStokTersedia.setEditable(false);
        txtStokTersedia.setHorizontalAlignment(JTextField.CENTER);
        txtStokTersedia.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtStokTersedia.setBounds(465, 24, 90, 36);
        formPilih.add(txtStokTersedia);

        formPilih.add(createLabel("Qty Beli:", 12, true, new Color(226, 232, 240))).setBounds(0, 76, 65, 36);
        txtJumlahBeli = new GlassTextField();
        txtJumlahBeli.setHorizontalAlignment(JTextField.CENTER);
        txtJumlahBeli.setBounds(65, 76, 85, 36);
        txtJumlahBeli.addActionListener(e -> tambahKeKeranjang());
        formPilih.add(txtJumlahBeli);

        GlassButton btnTambah = new GlassButton("+ Tambah Keranjang", new Color(14, 165, 233));
        btnTambah.setBounds(165, 76, 195, 36);
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        formPilih.add(btnTambah);

        GlassButton btnHapusItem = new GlassButton("Hapus Item", new Color(239, 68, 68));
        btnHapusItem.setBounds(375, 76, 130, 36);
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());
        formPilih.add(btnHapusItem);

        modelKeranjang = new DefaultTableModel(new String[]{"Kode", "Nama Barang", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        JScrollPane scrollKeranjang = new JScrollPane(tblKeranjang);
        styleGlassTable(tblKeranjang, scrollKeranjang);

        panelKiri.add(formPilih, BorderLayout.NORTH);
        panelKiri.add(scrollKeranjang, BorderLayout.CENTER);

        // --- PANEL KANAN: KACA PEMBAYARAN ---
        GlassPanel panelKanan = new GlassPanel(null, 24);
        panelKanan.setPreferredSize(new Dimension(345, 500));

        GlassPanel boxTotal = new GlassPanel(new BorderLayout(), 18);
        boxTotal.setBorder(new EmptyBorder(14, 18, 14, 18));
        boxTotal.setBounds(16, 16, 313, 95);

        JLabel lblTeksTotal = createLabel("TOTAL PEMBAYARAN", 11, true, new Color(125, 211, 252));
        lblDisplayTotal = createLabel("Rp 0", 28, true, new Color(52, 211, 153));
        lblDisplayTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        boxTotal.add(lblTeksTotal, BorderLayout.NORTH);
        boxTotal.add(lblDisplayTotal, BorderLayout.SOUTH);
        panelKanan.add(boxTotal);

        panelKanan.add(createLabel("Metode Pembayaran", 12, true, new Color(226, 232, 240))).setBounds(16, 128, 313, 20);
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer"});
        styleGlassComboBox(cmbMetodeBayar);
        cmbMetodeBayar.setBounds(16, 152, 313, 38);
        cmbMetodeBayar.addActionListener(e -> aturInputNominalOtomatis());
        panelKanan.add(cmbMetodeBayar);

        panelKanan.add(createLabel("Nominal Bayar (Rp)", 12, true, new Color(226, 232, 240))).setBounds(16, 204, 313, 20);
        txtNominalBayar = new GlassTextField();
        txtNominalBayar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtNominalBayar.setBounds(16, 228, 313, 42);
        panelKanan.add(txtNominalBayar);

        panelKanan.add(createLabel("Kembalian (Rp)", 12, true, new Color(226, 232, 240))).setBounds(16, 282, 313, 20);
        txtKembalian = new GlassTextField();
        txtKembalian.setText("0");
        txtKembalian.setEditable(false);
        txtKembalian.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtKembalian.setBounds(16, 306, 313, 42);
        panelKanan.add(txtKembalian);

        GlassButton btnProses = new GlassButton("PROSES & CETAK STRUK", new Color(16, 185, 129));
        btnProses.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnProses.setBounds(16, 372, 313, 48);
        btnProses.addActionListener(e -> prosesPembayaran());
        panelKanan.add(btnProses);

        GlassButton btnBatal = new GlassButton("Reset Transaksi", new Color(100, 116, 139));
        btnBatal.setBounds(16, 432, 313, 36);
        btnBatal.addActionListener(e -> mulaiTransaksiBaru());
        panelKanan.add(btnBatal);

        utama.add(panelKiri, BorderLayout.CENTER);
        utama.add(panelKanan, BorderLayout.EAST);
        return utama;
    }

    private JPanel buatPanelRiwayat() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 0, 0, 0));

        GlassPanel panel = new GlassPanel(new BorderLayout(12, 12), 24);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        modelRiwayat = new DefaultTableModel(new String[]{
            "ID Transaksi", "Tanggal", "Kasir", "Metode", "Total", "Bayar", "Kembalian"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblRiwayat = new JTable(modelRiwayat);
        JScrollPane scroll = new JScrollPane(tblRiwayat);
        styleGlassTable(tblRiwayat, scroll);

        GlassButton btnRefresh = new GlassButton("Refresh Riwayat Transaksi", new Color(14, 165, 233));
        btnRefresh.setPreferredSize(new Dimension(220, 38));
        btnRefresh.addActionListener(e -> muatRiwayat());

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnRefresh, BorderLayout.SOUTH);
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private void mulaiTransaksiBaru() {
        transaksiSaatIni = new Transaksi(layanan.generateIdTransaksi(), kasirAktif);
        modelKeranjang.setRowCount(0);
        lblDisplayTotal.setText("Rp 0");
        txtNominalBayar.setText("");
        txtKembalian.setText("0");
        txtJumlahBeli.setText("");
        cmbMetodeBayar.setSelectedIndex(0);
        muatDataBarang();
    }

    private void muatDataBarang() {
        daftarBarang = layanan.getSemuaBarang();
        cmbBarang.removeAllItems();
        for (Barang b : daftarBarang) {
            cmbBarang.addItem(b.getKodeBarang() + " - " + b.getNamaBarang());
        }
        tampilkanDetailBarangTerpilih();
    }

    private void tampilkanDetailBarangTerpilih() {
        int idx = cmbBarang.getSelectedIndex();
        if (idx >= 0 && idx < daftarBarang.size()) {
            Barang b = daftarBarang.get(idx);
            txtHarga.setText(String.format("Rp%,.0f", b.getHarga()));
            txtStokTersedia.setText(String.valueOf(b.getStok()));
        }
    }

    private void tambahKeKeranjang() {
        int idx = cmbBarang.getSelectedIndex();
        if (idx < 0) return;

        Barang barangDipilih = daftarBarang.get(idx);
        int jumlah;
        try {
            jumlah = Integer.parseInt(txtJumlahBeli.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah beli berupa angka valid (> 0)!", "Input Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int sudahDiKeranjang = 0;
        for (DetailTransaksi d : transaksiSaatIni.getDetailList()) {
            if (d.getBarang().getKodeBarang().equals(barangDipilih.getKodeBarang())) {
                sudahDiKeranjang += d.getJumlah();
            }
        }

        if (!barangDipilih.cekStokCukup(jumlah + sudahDiKeranjang)) {
            JOptionPane.showMessageDialog(this,
                "Stok tidak mencukupi! Sisa stok tersedia: " + barangDipilih.getStok(),
                "Stok Kurang", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DetailTransaksi detail = new DetailTransaksi(barangDipilih, jumlah);
        transaksiSaatIni.tambahDetail(detail);

        modelKeranjang.addRow(new Object[]{
            barangDipilih.getKodeBarang(),
            barangDipilih.getNamaBarang(),
            String.format("Rp%,.0f", barangDipilih.getHarga()),
            jumlah,
            String.format("Rp%,.0f", detail.hitungSubtotal())
        });

        lblDisplayTotal.setText(String.format("Rp %,.0f", transaksiSaatIni.hitungTotal()));
        txtJumlahBeli.setText("");
        aturInputNominalOtomatis();
    }

    private void hapusItemKeranjang() {
        int row = tblKeranjang.getSelectedRow();
        if (row >= 0) {
            transaksiSaatIni.getDetailList().remove(row);
            modelKeranjang.removeRow(row);
            lblDisplayTotal.setText(String.format("Rp %,.0f", transaksiSaatIni.hitungTotal()));
            aturInputNominalOtomatis();
        } else {
            JOptionPane.showMessageDialog(this, "Pilih baris item di tabel keranjang yang ingin dihapus!");
        }
    }

    private void aturInputNominalOtomatis() {
        String metode = (String) cmbMetodeBayar.getSelectedItem();
        if (metode != null && !metode.equals("Tunai")) {
            txtNominalBayar.setText(String.format("%.0f", transaksiSaatIni.getTotalBayar()));
            txtNominalBayar.setEditable(false);
        } else {
            txtNominalBayar.setEditable(true);
        }
    }

    private void prosesPembayaran() {
        if (transaksiSaatIni.getDetailList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double nominalBayar;
        try {
            nominalBayar = Double.parseDouble(txtNominalBayar.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal pembayaran yang valid!", "Input Salah", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String namaMetode = (String) cmbMetodeBayar.getSelectedItem();
        MetodePembayaran metode = new MetodePembayaran("MTD", namaMetode);
        transaksiSaatIni.setMetodeBayar(metode);

        if (!metode.validasiPembayaran(transaksiSaatIni.getTotalBayar(), nominalBayar)) {
            JOptionPane.showMessageDialog(this,
                "Nominal pembayaran kurang dari total belanja!",
                "Pembayaran Kurang", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double kembalian = transaksiSaatIni.hitungKembalian(nominalBayar);
        txtKembalian.setText(String.format("Rp %,.0f", kembalian));

        if (layanan.prosesSimpanTransaksi(transaksiSaatIni)) {
            Struk struk = new Struk("STR-" + System.currentTimeMillis() % 100000, transaksiSaatIni);
            struk.tampilkan();
            mulaiTransaksiBaru();
            muatRiwayat();
        } else {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan saat menyimpan transaksi ke database!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatRiwayat() {
        modelRiwayat.setRowCount(0);
        for (Object[] row : layanan.getRiwayatTransaksi()) {
            modelRiwayat.addRow(row);
        }
    }
}