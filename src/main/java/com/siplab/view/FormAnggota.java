package com.siplab.view;

import com.siplab.dao.AnggotaDao;
import com.siplab.model.Anggota;
import com.siplab.model.Dosen;
import com.siplab.model.Mahasiswa;
import com.siplab.util.Koneksi;
import com.siplab.util.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** CRUD data anggota (D3). Form tidak berisi SQL; semua akses data lewat AnggotaDao. */
public class FormAnggota extends JFrame {
    private final AnggotaDao dao = new AnggotaDao();

    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtNoHp = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JTextField txtNimNidn = new JTextField(20);
    private final JTextField txtProdiUnit = new JTextField(20);
    private final JLabel lblNimNidn = new JLabel("NIM");
    private final JLabel lblProdiUnit = new JLabel("Prodi");

    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "MAHASISWA", "DOSEN"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama", "No HP", "Jenis", "NIM/NIDN", "Prodi/Unit"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    /** Daftar yang sedang tampil, urutannya sama dengan baris tabel. */
    private List<Anggota> dataTampil = new ArrayList<>();
    private Anggota terpilih;

    public FormAnggota() {
        super("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buatPanel());
        pasangEvent();
        setPreferredSize(new Dimension(820, 560));
        pack();
        setLocationRelativeTo(null);
        muatData(null);
    }

    // ---------- tampilan ----------

    private JPanel buatPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Anggota"));
        baris(form, 0, new JLabel("Nama"), txtNama);
        baris(form, 1, new JLabel("No HP"), txtNoHp);
        baris(form, 2, new JLabel("Jenis"), cmbJenis);
        baris(form, 3, lblNimNidn, txtNimNidn);
        baris(form, 4, lblProdiUnit, txtProdiUnit);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(buatTombol("Simpan", e -> simpan()));
        tombol.add(buatTombol("Ubah", e -> ubah()));
        tombol.add(buatTombol("Hapus", e -> hapus()));
        tombol.add(buatTombol("Bersihkan", e -> bersihkan()));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST;
        form.add(tombol, g);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari (nama / NIM / NIDN):"));
        cari.add(txtCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cmbFilter);
        cari.add(buatTombol("Cari", e -> cari()));
        cari.add(buatTombol("Tampilkan Semua", e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            muatData(null);
        }));

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(false);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.NORTH);
        atas.add(cari, BorderLayout.SOUTH);
        root.add(atas, BorderLayout.NORTH);
        root.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return root;
    }

    private void baris(JPanel panel, int y, JLabel label, java.awt.Component input) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 6, 3, 6);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = y;
        panel.add(label, g);
        g.gridx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        panel.add(input, g);
    }

    private JButton buatTombol(String teks, java.awt.event.ActionListener aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(aksi);
        return b;
    }

    private void pasangEvent() {
        txtCari.addActionListener(e -> cari());   // tombol Enter = Cari
        cmbJenis.addActionListener(e -> {
            boolean dosen = "DOSEN".equals(cmbJenis.getSelectedItem());
            lblNimNidn.setText(dosen ? "NIDN" : "NIM");
            lblProdiUnit.setText(dosen ? "Unit" : "Prodi");
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0 && baris < dataTampil.size()) {
                isiForm(dataTampil.get(baris));
            }
        });
    }

    // ---------- aksi tombol ----------

    private void simpan() {
        try {
            Anggota a = bacaForm();
            a.setId(0);
            if (dao.kodeSudahAda(a)) {
                peringatan(lblNimNidn.getText() + " " + a.getNomorInduk() + " sudah dipakai anggota lain");
                return;
            }
            dao.simpan(a);
            info("Data anggota berhasil disimpan");
            bersihkan();
            muatData(null);
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            peringatan("Pilih dulu data anggota di tabel yang akan diubah");
            return;
        }
        try {
            Anggota a = bacaForm();
            a.setId(terpilih.getId());
            if (dao.kodeSudahAda(a)) {
                peringatan(lblNimNidn.getText() + " " + a.getNomorInduk() + " sudah dipakai anggota lain");
                return;
            }
            dao.ubah(a);
            info("Data anggota berhasil diubah");
            bersihkan();
            muatData(null);
        } catch (IllegalArgumentException ex) {
            peringatan(ex.getMessage());
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            peringatan("Pilih dulu data anggota di tabel yang akan dihapus");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus anggota '" + terpilih.getNama() + "'?", "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            info("Data anggota berhasil dihapus");
            bersihkan();
            muatData(null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Anggota ini tidak dapat dihapus karena masih memiliki riwayat peminjaman");
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void cari() {
        muatData(txtCari.getText().trim());
    }

    private void bersihkan() {
        txtNama.setText("");
        txtNoHp.setText("");
        txtNimNidn.setText("");
        txtProdiUnit.setText("");
        cmbJenis.setSelectedIndex(0);
        terpilih = null;
        tabel.clearSelection();
        txtNama.requestFocus();
    }

    // ---------- data ----------

    /** kata == null: tampilkan semua; selain itu cari dengan filter jenis (overloading cari). */
    private void muatData(String kata) {
        terpilih = null;
        try {
            if (kata == null) {
                dataTampil = dao.cariSemua();
            } else {
                dataTampil = dao.cari(kata, (String) cmbFilter.getSelectedItem());
            }
        } catch (SQLException ex) {
            galat(ex);
            return;
        }
        model.setRowCount(0);
        for (Anggota a : dataTampil) {
            model.addRow(new Object[]{a.getId(), a.getNama(), a.getNoHp(), a.getJenis(),
                    a.getNomorInduk(), a.getUnitAsal()});
        }
    }

    private void isiForm(Anggota a) {
        terpilih = a;
        txtNama.setText(a.getNama());
        txtNoHp.setText(a.getNoHp());
        cmbJenis.setSelectedItem(a.getJenis());
        txtNimNidn.setText(a.getNomorInduk());
        txtProdiUnit.setText(a.getUnitAsal());
    }

    /** Membaca dan memvalidasi isi form. Melempar IllegalArgumentException bila tidak sah. */
    private Anggota bacaForm() {
        String nama = Validasi.wajibIsi(txtNama.getText(), "Nama");
        String noHp = Validasi.harusAngka(txtNoHp.getText(), "No HP", 8, 15);
        String induk = Validasi.harusAngka(txtNimNidn.getText(), lblNimNidn.getText(), 5, 20);
        String asal = Validasi.wajibIsi(txtProdiUnit.getText(), lblProdiUnit.getText());
        if ("DOSEN".equals(cmbJenis.getSelectedItem())) {
            return new Dosen(0, nama, noHp, induk, asal);
        }
        return new Mahasiswa(0, nama, noHp, induk, asal);
    }

    // ---------- pesan ----------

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
