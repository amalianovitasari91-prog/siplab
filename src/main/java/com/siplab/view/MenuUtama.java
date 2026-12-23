package com.siplab.view;

import com.siplab.util.Sesi;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;

/** Menu utama aplikasi. */
public class MenuUtama extends JFrame {
    public MenuUtama() {
        super("SIPLab - Sistem Informasi Peminjaman Alat Laboratorium");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setJMenuBar(buatMenuBar());

        String nama = Sesi.getPetugasAktif() != null ? Sesi.getPetugasAktif().getNama() : "-";
        JLabel sambutan = new JLabel(
                "<html><div style='text-align:center'><h2>Selamat datang, " + nama + "</h2>"
                        + "SIPLab - Peminjaman Alat Laboratorium</div></html>", SwingConstants.CENTER);
        sambutan.setFont(sambutan.getFont().deriveFont(Font.PLAIN, 14f));
        setContentPane(sambutan);

        Ui.rapikan(this, "SIPLab");
        setPreferredSize(new Dimension(640, 400));
        pack();
        setLocationRelativeTo(null);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu master = new JMenu("Master");
        JMenuItem miAnggota = new JMenuItem("Anggota");
        JMenuItem miAlat = new JMenuItem("Alat");
        miAnggota.addActionListener(e -> new FormAnggota().setVisible(true));
        miAlat.addActionListener(e -> new FormAlat().setVisible(true));
        master.add(miAnggota);
        master.add(miAlat);

        JMenu transaksi = new JMenu("Transaksi");
        JMenuItem miPinjam = new JMenuItem("Peminjaman / Pengembalian");
        miPinjam.addActionListener(e -> new FormTransaksi().setVisible(true));
        transaksi.add(miPinjam);

        JMenu laporan = new JMenu("Laporan");
        JMenuItem miBukti = new JMenuItem("Bukti Peminjaman");
        JMenuItem miRekap = new JMenuItem("Rekap per Periode");
        miBukti.addActionListener(e -> new FormLaporan(0).setVisible(true));
        miRekap.addActionListener(e -> new FormLaporan(1).setVisible(true));
        laporan.add(miBukti);
        laporan.add(miRekap);

        JMenu keluar = new JMenu("Keluar");
        JMenuItem miLogout = new JMenuItem("Logout");
        JMenuItem miTutup = new JMenuItem("Tutup aplikasi");
        miLogout.addActionListener(e -> {
            Sesi.setPetugasAktif(null);
            new LoginForm().setVisible(true);
            dispose();
        });
        miTutup.addActionListener(e -> {
            int pilihan = JOptionPane.showConfirmDialog(this, "Tutup aplikasi?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
            if (pilihan == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        keluar.add(miLogout);
        keluar.add(miTutup);

        bar.add(master);
        bar.add(transaksi);
        bar.add(laporan);
        bar.add(keluar);
        return bar;
    }
}
