package com.umk.rental.view;

import com.umk.rental.dao.PetugasDao;
import com.umk.rental.model.Petugas;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Form login petugas. */
public class LoginForm extends JFrame {
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("SIRental - Login Petugas");
        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBorder(new EmptyBorder(15, 15, 5, 15));
        Tampilan.baris(isi, 0, "Username", txtUsername);
        Tampilan.baris(isi, 1, "Password", txtPassword);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> proses());
        getRootPane().setDefaultButton(btnLogin);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnLogin);

        add(isi, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void proses() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Tampilan.peringatan(this, "Username dan password wajib diisi");
            return;
        }
        try {
            Petugas petugas = petugasDao.login(user, pass);
            if (petugas == null) {
                Tampilan.peringatan(this, "Username atau password salah");
                return;
            }
            new MenuUtama(petugas).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Tampilan.galatDatabase(this, ex);
        }
    }
}
