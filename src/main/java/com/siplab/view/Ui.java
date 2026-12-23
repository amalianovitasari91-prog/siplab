package com.siplab.view;

import com.siplab.util.Koneksi;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/** Bantuan tampilan yang dipakai semua form: warna, gaya tombol/tabel, dan kotak pesan. */
final class Ui {
    private static final Color BIRU = new Color(31, 78, 121);
    private static final Color LATAR = new Color(245, 247, 250);
    private static final Color SELANG = new Color(234, 241, 248);

    private Ui() {
    }

    /** Dipanggil sebelum pack(): merapikan semua komponen dan menambah pita judul (boleh null). */
    static void rapikan(JFrame frame, String judul) {
        gayakan(frame.getContentPane());
        if (judul != null) {
            JLabel pita = new JLabel(judul);
            pita.setOpaque(true);
            pita.setBackground(BIRU);
            pita.setForeground(Color.WHITE);
            pita.setFont(pita.getFont().deriveFont(Font.BOLD, 17f));
            pita.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            JPanel bungkus = new JPanel(new BorderLayout());
            bungkus.add(pita, BorderLayout.NORTH);
            bungkus.add(frame.getContentPane(), BorderLayout.CENTER);
            frame.setContentPane(bungkus);
        }
    }

    /** Menelusuri komponen satu per satu (rekursif). */
    private static void gayakan(Component c) {
        if (c instanceof JPanel || c instanceof JTabbedPane) {
            c.setBackground(LATAR);
        }
        if (c instanceof JButton) {
            JButton b = (JButton) c;
            b.setUI(new BasicButtonUI());
            b.setBackground(BIRU);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else if (c instanceof JTable) {
            gayakanTabel((JTable) c);
        } else if (c instanceof Container) {
            for (Component anak : ((Container) c).getComponents()) {
                gayakan(anak);
            }
        }
    }

    private static void gayakanTabel(JTable t) {
        t.setRowHeight(26);
        t.getTableHeader().setFont(t.getFont().deriveFont(Font.BOLD));
        t.getTableHeader().setBackground(SELANG);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                           boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
                if (!dipilih) {
                    setBackground(baris % 2 == 0 ? Color.WHITE : SELANG);
                }
                return this;
            }
        });
    }

    /** Model tabel yang selnya tidak bisa diketik. */
    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    static void galat(Component induk, SQLException ex) {
        JOptionPane.showMessageDialog(induk, Koneksi.pesanRamah(ex), "Kesalahan database",
                JOptionPane.ERROR_MESSAGE);
    }
}
