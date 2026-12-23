package com.siplab.view;

import com.siplab.dao.PetugasDao;
import com.siplab.model.Petugas;
import com.siplab.util.Koneksi;
import com.siplab.util.Sesi;
import com.siplab.util.Validasi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

/** Form login petugas. Tidak berisi SQL: pengecekan dilakukan PetugasDao. */
public class LoginForm extends JFrame {
    private final PetugasDao petugasDao = new PetugasDao();
    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);

    public LoginForm() {
        super("SIPLab - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("SIPLab - Login Petugas", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));

        JButton btnLogin = new JButton("Login");
        JButton btnBatal = new JButton("Batal");
        btnLogin.addActionListener(e -> prosesLogin());
        btnBatal.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin);   // tombol Enter = Login

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panel.add(judul, g);
        g.gridwidth = 1; g.gridy = 1; g.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Username"), g);
        g.gridx = 1;
        panel.add(txtUsername, g);
        g.gridx = 0; g.gridy = 2;
        panel.add(new JLabel("Password"), g);
        g.gridx = 1;
        panel.add(txtPassword, g);
        JPanel tombol = new JPanel();
        tombol.add(btnLogin);
        tombol.add(btnBatal);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.anchor = GridBagConstraints.CENTER;
        panel.add(tombol, g);

        setContentPane(panel);
        Ui.rapikan(this, null);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        try {
            String user = Validasi.wajibIsi(txtUsername.getText(), "Username");
            String pass = Validasi.wajibIsi(new String(txtPassword.getPassword()), "Password");
            Petugas petugas = petugasDao.login(user, pass);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Login gagal", JOptionPane.WARNING_MESSAGE);
                txtPassword.setText("");
                return;
            }
            Sesi.setPetugasAktif(petugas);
            new MenuUtama().setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input belum lengkap",
                    JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, Koneksi.pesanRamah(ex), "Koneksi database gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
