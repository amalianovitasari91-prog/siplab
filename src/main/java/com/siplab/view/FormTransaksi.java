package com.siplab.view;

import com.siplab.dao.AlatDao;
import com.siplab.dao.AnggotaDao;
import com.siplab.model.Alat;
import com.siplab.model.Anggota;
import com.siplab.model.DetailPeminjaman;
import com.siplab.model.Peminjaman;
import com.siplab.model.RingkasanPeminjaman;
import com.siplab.service.PeminjamanService;
import com.siplab.util.Format;
import com.siplab.util.Koneksi;
import com.siplab.util.Sesi;
import com.siplab.util.Validasi;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Form transaksi master-detail (D4). Tab 1: peminjaman baru. Tab 2: pengembalian.
 * Form tidak berisi SQL dan tidak menghitung aturan bisnis; semuanya lewat PeminjamanService.
 */
public class FormTransaksi extends JFrame {
    private final PeminjamanService service = new PeminjamanService();
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final AlatDao alatDao = new AlatDao();

    // ----- tab 1: peminjaman baru -----
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JLabel lblAturan = new JLabel(" ");
    private final JComboBox<Alat> cmbAlat = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField("1", 6);
    private final List<DetailPeminjaman> draft = new ArrayList<>();
    private final DefaultTableModel modelDraft = buatModel("Kode", "Nama alat", "Jenis", "Jumlah");
    private final JTable tblDraft = new JTable(modelDraft);

    // ----- tab 2: pengembalian -----
    private final DefaultTableModel modelRiwayat =
            buatModel("No", "Tanggal", "Anggota", "Status", "Total alat", "Total denda");
    private final JTable tblRiwayat = new JTable(modelRiwayat);
    private final DefaultTableModel modelDetail =
            buatModel("Kode", "Nama alat", "Jenis", "Jumlah", "Tgl kembali", "Denda");
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 12);
    private final JLabel lblInfo = new JLabel(" ");
    private List<RingkasanPeminjaman> riwayat = new ArrayList<>();
    private String noTerpilih;

    public FormTransaksi() {
        super("Transaksi Peminjaman dan Pengembalian");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Peminjaman Baru", buatTabPinjam());
        tab.addTab("Pengembalian", buatTabKembali());
        setContentPane(tab);

        pasangEvent();
        setPreferredSize(new Dimension(900, 640));
        pack();
        setLocationRelativeTo(null);

        muatMaster();
        muatRiwayat();
    }

    // =====================================================================
    // tampilan
    // =====================================================================

    private JPanel buatTabPinjam() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel header = new JPanel(new GridBagLayout());
        header.setBorder(BorderFactory.createTitledBorder("Data Peminjaman (header)"));
        baris(header, 0, "No transaksi", new JLabel("dibuat otomatis saat disimpan"));
        baris(header, 1, "Tanggal pinjam", txtTanggal);
        baris(header, 2, "Anggota", cmbAnggota);
        baris(header, 3, "Aturan", lblAturan);
        String namaPetugas = Sesi.getPetugasAktif() != null ? Sesi.getPetugasAktif().getNama() : "-";
        baris(header, 4, "Petugas", new JLabel(namaPetugas));

        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tambah.add(new JLabel("Alat:"));
        tambah.add(cmbAlat);
        tambah.add(new JLabel("Jumlah:"));
        tambah.add(txtJumlah);
        tambah.add(tombol("Tambah ke daftar", e -> tambahKeDraft()));
        tambah.add(tombol("Hapus baris", e -> hapusDariDraft()));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);

        tblDraft.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createTitledBorder("Daftar alat yang dipinjam (detail)"));
        tengah.add(new JScrollPane(tblDraft), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(tombol("Simpan Peminjaman", e -> simpanPeminjaman()));
        bawah.add(tombol("Kosongkan Daftar", e -> kosongkanDraft()));

        root.add(atas, BorderLayout.NORTH);
        root.add(tengah, BorderLayout.CENTER);
        root.add(bawah, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buatTabKembali() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Daftar transaksi (pilih satu)"));
        atas.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        atas.setPreferredSize(new Dimension(0, 210));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createTitledBorder("Detail transaksi terpilih"));
        tengah.add(new JScrollPane(new JTable(modelDetail)), BorderLayout.CENTER);
        tengah.add(lblInfo, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(new JLabel("Tanggal kembali (yyyy-MM-dd):"));
        bawah.add(txtTglKembali);
        bawah.add(tombol("Hitung Denda (pratinjau)", e -> pratinjau()));
        bawah.add(tombol("Kembalikan", e -> kembalikan()));
        bawah.add(tombol("Segarkan", e -> {
            muatMaster();
            muatRiwayat();
        }));

        root.add(atas, BorderLayout.NORTH);
        root.add(tengah, BorderLayout.CENTER);
        root.add(bawah, BorderLayout.SOUTH);
        return root;
    }

    private void baris(JPanel panel, int y, String label, java.awt.Component input) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 6, 3, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = y;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        panel.add(input, g);
    }

    private JButton tombol(String teks, java.awt.event.ActionListener aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(aksi);
        return b;
    }

    private static DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void pasangEvent() {
        cmbAnggota.addActionListener(e -> perbaruiAturan());
        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            int baris = tblRiwayat.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0 && baris < riwayat.size()) {
                pilihTransaksi(riwayat.get(baris).getNo());
            }
        });
    }

    // =====================================================================
    // tab 1: peminjaman baru
    // =====================================================================

    private void perbaruiAturan() {
        Anggota a = (Anggota) cmbAnggota.getSelectedItem();
        if (a == null) {
            lblAturan.setText(" ");
            return;
        }
        // getBatasPinjam() dan getLamaPinjam() polimorfis: nilainya mengikuti Mahasiswa atau Dosen
        lblAturan.setText("Batas " + a.getBatasPinjam() + " alat per transaksi, lama pinjam "
                + a.getLamaPinjam() + " hari");
    }

    private void tambahKeDraft() {
        try {
            Alat alat = (Alat) cmbAlat.getSelectedItem();
            if (alat == null) {
                throw new IllegalArgumentException("Pilih alat terlebih dahulu");
            }
            int jumlah = Validasi.bilanganBulat(txtJumlah.getText(), "Jumlah");
            DetailPeminjaman baru = new DetailPeminjaman(alat, jumlah);   // jumlah <= 0 ditolak setter

            for (DetailPeminjaman d : draft) {
                if (d.getAlat().getKode().equals(alat.getKode())) {        // alat sama: jumlah digabung
                    periksaStok(alat, d.getJumlah() + jumlah);
                    d.setJumlah(d.getJumlah() + jumlah);
                    tampilkanDraft();
                    return;
                }
            }
            periksaStok(alat, jumlah);
            draft.add(baru);
            tampilkanDraft();
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void periksaStok(Alat alat, int jumlahDiminta) {
        if (jumlahDiminta > alat.getStok()) {
            throw new IllegalArgumentException("Stok " + alat.getNama() + " tidak cukup (tersedia "
                    + alat.getStok() + ", diminta " + jumlahDiminta + ")");
        }
    }

    private void hapusDariDraft() {
        int baris = tblDraft.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih dulu baris alat yang akan dihapus dari daftar");
            return;
        }
        draft.remove(baris);
        tampilkanDraft();
    }

    private void kosongkanDraft() {
        draft.clear();
        tampilkanDraft();
    }

    private void tampilkanDraft() {
        modelDraft.setRowCount(0);
        for (DetailPeminjaman d : draft) {
            modelDraft.addRow(new Object[]{d.getAlat().getKode(), d.getAlat().getNama(),
                    d.getAlat().getJenis(), d.getJumlah()});
        }
    }

    private void simpanPeminjaman() {
        try {
            Anggota anggota = (Anggota) cmbAnggota.getSelectedItem();
            LocalDate tanggal = Validasi.tanggal(txtTanggal.getText(), "Tanggal pinjam");
            Peminjaman p = service.pinjam(anggota, Sesi.getPetugasAktif(), tanggal, new ArrayList<>(draft));
            info("Peminjaman " + p.getNo() + " berhasil disimpan.\nJatuh tempo: " + p.getJatuhTempo());
            kosongkanDraft();
            muatMaster();
            muatRiwayat();
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
            muatMaster();     // stok di layar disegarkan, siapa tahu stok berubah dari jendela lain
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    // =====================================================================
    // tab 2: pengembalian
    // =====================================================================

    private void pilihTransaksi(String no) {
        noTerpilih = no;
        try {
            Peminjaman p = service.cariByNo(no);
            if (p != null) {
                tampilkanDetail(p, "tersimpan");
            }
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void pratinjau() {
        try {
            LocalDate tgl = Validasi.tanggal(txtTglKembali.getText(), "Tanggal kembali");
            Peminjaman p = service.pratinjauPengembalian(noTerpilih, tgl);
            tampilkanDetail(p, "PRATINJAU, belum disimpan");
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void kembalikan() {
        try {
            LocalDate tgl = Validasi.tanggal(txtTglKembali.getText(), "Tanggal kembali");
            if (noTerpilih == null) {
                throw new IllegalArgumentException("Pilih dulu transaksi di tabel");
            }
            int ok = JOptionPane.showConfirmDialog(this,
                    "Kembalikan semua alat pada transaksi " + noTerpilih + " per tanggal " + tgl + "?",
                    "Konfirmasi pengembalian", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                return;
            }
            Peminjaman p = service.kembalikan(noTerpilih, tgl);
            info("Pengembalian " + p.getNo() + " berhasil dicatat.\nTotal denda: " + Format.rupiah(p.getTotalDenda()));
            muatMaster();
            muatRiwayat();
            tampilkanDetail(p, "tersimpan");
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void tampilkanDetail(Peminjaman p, String keterangan) {
        modelDetail.setRowCount(0);
        for (DetailPeminjaman d : p.getDetails()) {
            modelDetail.addRow(new Object[]{d.getAlat().getKode(), d.getAlat().getNama(), d.getAlat().getJenis(),
                    d.getJumlah(), d.getTglKembali() == null ? "-" : d.getTglKembali().toString(),
                    Format.rupiah(d.getDenda())});
        }
        lblInfo.setText(" " + p.getNo() + " | " + p.getAnggota() + " | Pinjam " + p.getTanggal()
                + " | Jatuh tempo " + p.getJatuhTempo() + " | Total denda " + Format.rupiah(p.getTotalDenda())
                + " (" + keterangan + ")");
    }

    // =====================================================================
    // data
    // =====================================================================

    /** Memuat ulang daftar anggota dan alat (stok terbaru) ke kotak pilihan. */
    private void muatMaster() {
        try {
            Anggota anggotaDipilih = (Anggota) cmbAnggota.getSelectedItem();
            Alat alatDipilih = (Alat) cmbAlat.getSelectedItem();

            List<Anggota> daftarAnggota = anggotaDao.cariSemua();
            List<Alat> daftarAlat = alatDao.cariSemua();
            cmbAnggota.setModel(new DefaultComboBoxModel<>(daftarAnggota.toArray(new Anggota[0])));
            cmbAlat.setModel(new DefaultComboBoxModel<>(daftarAlat.toArray(new Alat[0])));

            if (anggotaDipilih != null) {
                for (Anggota a : daftarAnggota) {
                    if (a.getId() == anggotaDipilih.getId()) {
                        cmbAnggota.setSelectedItem(a);
                    }
                }
            }
            if (alatDipilih != null) {
                for (Alat a : daftarAlat) {
                    if (a.getKode().equals(alatDipilih.getKode())) {
                        cmbAlat.setSelectedItem(a);
                    }
                }
            }
            perbaruiAturan();
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void muatRiwayat() {
        try {
            riwayat = service.daftarTransaksi();
        } catch (SQLException ex) {
            galat(ex);
            return;
        }
        noTerpilih = null;
        modelRiwayat.setRowCount(0);
        for (RingkasanPeminjaman r : riwayat) {
            modelRiwayat.addRow(new Object[]{r.getNo(), r.getTanggal(), r.getNamaAnggota(), r.getStatus(),
                    r.getTotalAlat(), Format.rupiah(r.getTotalDenda())});
        }
    }

    // =====================================================================
    // pesan
    // =====================================================================

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void galat(SQLException ex) {
        JOptionPane.showMessageDialog(this, Koneksi.pesanRamah(ex), "Kesalahan database",
                JOptionPane.ERROR_MESSAGE);
    }
}
