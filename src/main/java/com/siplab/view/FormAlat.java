package com.siplab.view;

import com.siplab.dao.AlatDao;
import com.siplab.model.Alat;
import com.siplab.model.AlatElektronik;
import com.siplab.model.AlatNonElektronik;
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
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** CRUD data alat (D3). Form tidak berisi SQL; semua akses data lewat AlatDao. */
public class FormAlat extends JFrame {
    private final AlatDao dao = new AlatDao();

    private final JTextField txtKode = new JTextField(20);
    private final JTextField txtNama = new JTextField(20);
    private final JTextField txtStok = new JTextField(20);
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"ELEKTRONIK", "NONELEKTRONIK"});

    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<String> cmbFilter =
            new JComboBox<>(new String[]{"SEMUA", "ELEKTRONIK", "NONELEKTRONIK"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Stok", "Jenis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    /** Daftar yang sedang tampil, urutannya sama dengan baris tabel. */
    private List<Alat> dataTampil = new ArrayList<>();
    private Alat terpilih;

    public FormAlat() {
        super("Data Alat Laboratorium");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buatPanel());
        pasangEvent();
        setPreferredSize(new Dimension(760, 520));
        pack();
        setLocationRelativeTo(null);
        muatData(null);
    }

    // ---------- tampilan ----------

    private JPanel buatPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Alat"));
        baris(form, 0, new JLabel("Kode"), txtKode);
        baris(form, 1, new JLabel("Nama"), txtNama);
        baris(form, 2, new JLabel("Stok"), txtStok);
        baris(form, 3, new JLabel("Jenis"), cmbJenis);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(buatTombol("Simpan", e -> simpan()));
        tombol.add(buatTombol("Ubah", e -> ubah()));
        tombol.add(buatTombol("Hapus", e -> hapus()));
        tombol.add(buatTombol("Bersihkan", e -> bersihkan()));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST;
        form.add(tombol, g);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari (kode / nama):"));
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

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.NORTH);
        atas.add(cari, BorderLayout.SOUTH);
        root.add(atas, BorderLayout.NORTH);
        root.add(new JScrollPane(tabel), BorderLayout.CENTER);
        return root;
    }

    private void baris(JPanel panel, int y, JLabel label, Component input) {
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
            Alat a = bacaForm();
            if (dao.kodeSudahAda(a.getKode())) {
                peringatan("Kode alat " + a.getKode() + " sudah dipakai alat lain");
                return;
            }
            dao.simpan(a);
            info("Data alat berhasil disimpan");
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
            peringatan("Pilih dulu data alat di tabel yang akan diubah");
            return;
        }
        try {
            Alat a = bacaForm();      // kode tetap sama dengan data terpilih (kolom kode terkunci)
            dao.ubah(a);
            info("Data alat berhasil diubah");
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
            peringatan("Pilih dulu data alat di tabel yang akan dihapus");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Hapus alat '" + terpilih.getNama() + "'?", "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.hapus(terpilih);
            info("Data alat berhasil dihapus");
            bersihkan();
            muatData(null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Alat ini tidak dapat dihapus karena sudah tercatat pada transaksi peminjaman");
        } catch (SQLException ex) {
            galat(ex);
        }
    }

    private void cari() {
        muatData(txtCari.getText().trim());
    }

    private void bersihkan() {
        txtKode.setText("");
        txtNama.setText("");
        txtStok.setText("");
        cmbJenis.setSelectedIndex(0);
        txtKode.setEditable(true);
        terpilih = null;
        tabel.clearSelection();
        txtKode.requestFocus();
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
        for (Alat a : dataTampil) {
            model.addRow(new Object[]{a.getKode(), a.getNama(), a.getStok(), a.getJenis()});
        }
    }

    private void isiForm(Alat a) {
        terpilih = a;
        txtKode.setText(a.getKode());
        txtKode.setEditable(false);     // kode adalah primary key, tidak boleh diubah
        txtNama.setText(a.getNama());
        txtStok.setText(String.valueOf(a.getStok()));
        cmbJenis.setSelectedItem(a.getJenis());
    }

    /** Membaca dan memvalidasi isi form. Melempar IllegalArgumentException bila tidak sah. */
    private Alat bacaForm() {
        String kode = Validasi.maksPanjang(Validasi.wajibIsi(txtKode.getText(), "Kode alat"), "Kode alat", 10);
        String nama = Validasi.maksPanjang(Validasi.wajibIsi(txtNama.getText(), "Nama alat"), "Nama alat", 100);
        int stok = Validasi.bilanganBulat(txtStok.getText(), "Stok");   // nilai negatif ditolak setter model
        if ("ELEKTRONIK".equals(cmbJenis.getSelectedItem())) {
            return new AlatElektronik(kode, nama, stok);
        }
        return new AlatNonElektronik(kode, nama, stok);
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
