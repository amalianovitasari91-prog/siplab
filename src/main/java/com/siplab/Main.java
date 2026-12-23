package com.siplab;

import com.siplab.view.LoginForm;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Titik masuk aplikasi SIPLab.
 * Tanpa argumen: membuka form login (GUI Swing).
 * Dengan argumen --demo: menjalankan demo polymorphism Hari 1 di konsol.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            DemoPolymorphism.main(new String[0]);
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // pakai tampilan bawaan Swing bila L&F tidak tersedia
        }
        // jaring pengaman: error yang tidak terduga tetap tampil sebagai pesan, bukan diam saja
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> JOptionPane.showMessageDialog(null,
                "Terjadi kesalahan: " + e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE));
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
