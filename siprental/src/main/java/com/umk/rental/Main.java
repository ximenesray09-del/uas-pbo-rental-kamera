package com.umk.rental;

import com.umk.rental.view.LoginForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik masuk aplikasi SIRental. */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "demo".equalsIgnoreCase(args[0])) {
            DemoPolimorfisme.jalankan(); // demo konsol tanpa database
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // gunakan tampilan bawaan Swing bila look and feel sistem tidak tersedia
        }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
