package view;

import java.awt.*;
import javax.swing.*;
import model.Pengguna;
import service.AuthService;
import view.GlassUI.*;
import view.GlassUI.*;
import static view.GlassUI.*;

public class FormLogin extends JFrame {

    private GlassTextField txtUsername;
    private GlassPasswordField txtPassword;
    private GlassButton btnLogin;

    public FormLogin() {
        setTitle("Login - Rafly Jaya Ban Liquid POS");
        setSize(520, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        LiquidBackgroundPanel bg = new LiquidBackgroundPanel(null);
        setContentPane(bg);

        // Kartu kaca mengambang di tengah
        GlassPanel card = new GlassPanel(null, 28);
        card.setBounds(55, 35, 395, 355);
        bg.add(card);

        JLabel lblBadge = createLabel("POINT OF SALE SYSTEM", 11, true, new Color(125, 211, 252));
        lblBadge.setHorizontalAlignment(SwingConstants.CENTER);
        lblBadge.setBounds(20, 25, 355, 20);
        card.add(lblBadge);

        JLabel lblJudul = createLabel("RAFLY JAYA BAN", 24, true, Color.WHITE);
        lblJudul.setHorizontalAlignment(SwingConstants.CENTER);
        lblJudul.setBounds(20, 48, 355, 34);
        card.add(lblJudul);

        JLabel lblSub = createLabel("Masuk untuk mengelola kasir & persediaan", 12, false, new Color(203, 213, 225));
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);
        lblSub.setBounds(20, 82, 355, 20);
        card.add(lblSub);

        JLabel lblUser = createLabel("Username", 12, true, new Color(226, 232, 240));
        lblUser.setBounds(42, 122, 310, 20);
        card.add(lblUser);

        txtUsername = new GlassTextField();
        txtUsername.setBounds(42, 146, 310, 40);
        card.add(txtUsername);

        JLabel lblPass = createLabel("Password", 12, true, new Color(226, 232, 240));
        lblPass.setBounds(42, 198, 310, 20);
        card.add(lblPass);

        txtPassword = new GlassPasswordField();
        txtPassword.setBounds(42, 222, 310, 40);
        card.add(txtPassword);

        btnLogin = new GlassButton("MASUK KE SISTEM", new Color(14, 165, 233));
        btnLogin.setBounds(42, 282, 310, 44);
        card.add(btnLogin);

        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Username dan Password tidak boleh kosong!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AuthService auth = new AuthService();
        Pengguna user = auth.login(username, password);

        if (user != null) {
            user.bukaDashboard();
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Username atau Password salah!",
                "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}