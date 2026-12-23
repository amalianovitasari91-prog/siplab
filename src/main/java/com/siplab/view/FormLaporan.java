package com.siplab.view;

import com.siplab.model.DetailPeminjaman;
import com.siplab.model.Peminjaman;
import com.siplab.model.RekapAnggota;
import com.siplab.model.RingkasanPeminjaman;
import com.siplab.service.PeminjamanService;
import com.siplab.util.Format;
import com.siplab.util.LaporanPdf;
import com.siplab.util.Validasi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Laporan L1 (bukti peminjaman) dan L2 (rekap per periode): pratinjau lalu ekspor PDF. Tanpa SQL. */
public class FormLaporan extends JFrame {
    private final PeminjamanService service = new PeminjamanService();

    private final JComboBox<String> cmbNo = new JComboBox<>();
    private final DefaultTableModel modelBukti = Ui.modelTabel("Kode", "Nama alat", "Jenis", "Jumlah", "Tgl kembali", "Denda");
    private final JTextArea txtBukti = area();

    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel modelRekap = Ui.modelTabel("Anggota", "Jenis", "Jumlah pinjam", "Total alat", "Total denda");
    private final JTextArea txtRekap = area();

    // isi laporan yang sedang dipratinjau (dipakai saat ekspor)
    private String ketBukti;
    private String noBukti;
    private String ketRekap;
    private String totalRekap;

    public FormLaporan(int tabAwal) {
        super("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JTabbedPane tab = new JTabbedPane();

        JPanel pilihNo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pilihNo.add(new JLabel("No transaksi:"));
        pilihNo.add(cmbNo);
        pilihNo.add(tombol("Tampilkan", this::tampilBukti));
        pilihNo.add(tombol("Ekspor PDF", this::eksporBukti));
        tab.addTab("Bukti Peminjaman", halaman(pilihNo, txtBukti, modelBukti));

        JPanel periode = new JPanel(new FlowLayout(FlowLayout.LEFT));
        periode.add(new JLabel("Tanggal awal:"));
        periode.add(txtAwal);
        periode.add(new JLabel("Tanggal akhir:"));
        periode.add(txtAkhir);
        periode.add(tombol("Tampilkan", this::tampilRekap));
        periode.add(tombol("Ekspor PDF", this::eksporRekap));
        tab.addTab("Rekap per Periode", halaman(periode, txtRekap, modelRekap));

        // kalau pilihan diganti, pratinjau lama dianggap tidak berlaku
        cmbNo.addActionListener(e -> noBukti = null);

        tab.setSelectedIndex(tabAwal);
        setContentPane(tab);
        Ui.rapikan(this, "Laporan");
        setPreferredSize(new Dimension(860, 560));
        pack();
        setLocationRelativeTo(null);
        muatNomor();
    }

    private static JTextArea area() {
        JTextArea a = new JTextArea(4, 40);
        a.setEditable(false);
        a.setMargin(new Insets(8, 8, 8, 8));
        return a;
    }

    private JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private JPanel halaman(JPanel kontrol, JTextArea info, DefaultTableModel model) {
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(kontrol, BorderLayout.NORTH);
        atas.add(info, BorderLayout.CENTER);
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(atas, BorderLayout.NORTH);
        root.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return root;
    }

    private void muatNomor() {
        try {
            for (RingkasanPeminjaman r : service.daftarTransaksi()) {
                cmbNo.addItem(r.getNo());
            }
        } catch (SQLException ex) {
            Ui.galat(this, ex);
        }
    }

    private void tampilBukti() {
        try {
            String no = (String) cmbNo.getSelectedItem();
            if (no == null) {
                throw new IllegalArgumentException("Belum ada transaksi");
            }
            Peminjaman p = service.cariByNo(no);
            if (p == null) {
                throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan");
            }
            modelBukti.setRowCount(0);
            for (DetailPeminjaman d : p.getDetails()) {
                modelBukti.addRow(new Object[]{d.getAlat().getKode(), d.getAlat().getNama(), d.getAlat().getJenis(),
                        d.getJumlah(), d.getTglKembali() == null ? "-" : d.getTglKembali(),
                        Format.rupiah(d.getDenda())});
            }
            ketBukti = "No transaksi : " + p.getNo()
                    + "\nAnggota : " + p.getAnggota().getNama() + " (" + p.getAnggota().getJenis() + ", "
                    + p.getAnggota().getNomorInduk() + ")"
                    + "\nPetugas : " + p.getPetugas().getNama()
                    + "\nTanggal pinjam : " + p.getTanggal() + "   Jatuh tempo : " + p.getJatuhTempo()
                    + "\nStatus : " + p.getStatus();
            noBukti = no;
            txtBukti.setText(ketBukti + "\nTotal denda : " + Format.rupiah(p.getTotalDenda()));
        } catch (IllegalArgumentException ex) {
            Ui.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Ui.galat(this, ex);
        }
    }

    private void tampilRekap() {
        ketRekap = null;
        modelRekap.setRowCount(0);
        txtRekap.setText("");
        try {
            LocalDate awal = Validasi.tanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Validasi.tanggal(txtAkhir.getText(), "Tanggal akhir");
            int transaksi = 0;
            int alat = 0;
            int denda = 0;
            for (RekapAnggota r : service.rekapPeriode(awal, akhir)) {
                modelRekap.addRow(new Object[]{r.getNama(), r.getJenis(), r.getJumlahTransaksi(),
                        r.getTotalAlat(), Format.rupiah(r.getTotalDenda())});
                transaksi += r.getJumlahTransaksi();
                alat += r.getTotalAlat();
                denda += r.getTotalDenda();
            }
            if (modelRekap.getRowCount() == 0) {
                Ui.info(this, "Tidak ada transaksi pada periode tersebut");
                return;
            }
            ketRekap = "Periode : " + awal + " s.d. " + akhir;
            totalRekap = "Total: " + transaksi + " transaksi, " + alat + " alat, denda " + Format.rupiah(denda);
            txtRekap.setText(ketRekap + "\n" + totalRekap);
        } catch (IllegalArgumentException ex) {
            Ui.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Ui.galat(this, ex);
        }
    }

    private void eksporBukti() {
        if (noBukti == null) {
            Ui.peringatan(this, "Klik Tampilkan dulu");
            return;
        }
        ekspor("Bukti-" + noBukti + ".pdf", "BUKTI PEMINJAMAN", ketBukti, modelBukti,
                txtBukti.getText().substring(txtBukti.getText().indexOf("Total denda")));
    }

    private void eksporRekap() {
        if (ketRekap == null) {
            Ui.peringatan(this, "Klik Tampilkan dulu");
            return;
        }
        ekspor("Rekap-Peminjaman.pdf", "REKAP PEMINJAMAN", ketRekap, modelRekap, totalRekap);
    }

    private void ekspor(String namaFile, String judul, String ket, DefaultTableModel data, String penutup) {
        JFileChooser pilih = new JFileChooser();
        pilih.setSelectedFile(new File(namaFile));
        if (pilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = pilih.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getPath() + ".pdf");
        }
        try {
            LaporanPdf.buat(file, judul, ket, data, penutup);
            Ui.info(this, "PDF tersimpan:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            Ui.peringatan(this, "PDF gagal disimpan. Tutup file itu bila sedang terbuka.\n" + ex.getMessage());
            return;
        }
        try {
            Desktop.getDesktop().open(file);   // buka PDF; cetak dari aplikasi pembaca PDF
        } catch (IOException | UnsupportedOperationException ex) {
            Ui.info(this, "Buka file PDF secara manual untuk mencetak.");
        }
    }
}
