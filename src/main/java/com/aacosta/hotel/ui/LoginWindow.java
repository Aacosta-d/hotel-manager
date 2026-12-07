package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Role;
import com.aacosta.hotel.model.User;
import java.awt.Color;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import net.miginfocom.swing.MigLayout;

public final class LoginWindow extends JFrame {

    private record Session(User user, Guest guest) { }

    private final Services services;

    public LoginWindow(Services services) {
        super("Hotel Manager");
        this.services = services;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        JPanel brand = new JPanel(new MigLayout("insets 48, fill, wrap", "[]", "push[]8[]push"));
        brand.setBackground(Theme.BROWN);
        JLabel name = Ui.title("Hotel Manager");
        name.setForeground(Theme.AMBER);
        brand.add(name);
        brand.add(Ui.text("<html><div style='width:170px'>" + t("Rooms, guests and reservations in one place.") + "</div></html>", Color.WHITE));

        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JButton logIn = Ui.primary(t("Log in"));
        logIn.addActionListener(e -> logIn(logIn, email.getText(), new String(password.getPassword())));
        getRootPane().setDefaultButton(logIn);

        JPanel form = new JPanel(new MigLayout("insets 24 48 48 48, fill, wrap", "[grow, fill]", "[]push[]18[]4[]12[]4[]20[]8[]push"));
        form.add(Ui.languageSwitch(this::build), "right, growx 0");
        form.add(Ui.title(t("Welcome back")));
        form.add(new JLabel(t("Email")));
        form.add(email);
        form.add(new JLabel(t("Password")));
        form.add(password);
        form.add(logIn);
        form.add(Ui.button(t("Create a guest account"), this::register));

        JPanel content = new JPanel(new MigLayout("insets 0, gap 0, fill", "[340!, fill][grow, fill]", "[grow, fill]"));
        content.add(brand);
        content.add(form);
        setContentPane(content);
        revalidate();
    }

    private void logIn(JButton button, String email, String password) {
        button.setEnabled(false);
        Ui.load(this, () -> {
            try {
                User user = services.accounts().logIn(email, password);
                return new Session(user, user.role() == Role.GUEST ? services.guests().forUser(user) : null);
            } finally {
                javax.swing.SwingUtilities.invokeLater(() -> button.setEnabled(true));
            }
        }, session -> {
            new MainWindow(services, session.user(), session.guest()).setVisible(true);
            dispose();
        });
    }

    private void register() {
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        GuestForm details = new GuestForm(null);
        JPanel form = new JPanel(new MigLayout("insets 0, wrap, gapy 0"));
        form.add(Ui.fields(t("Email"), email, t("Password (8+)"), password), "right");
        form.add(details.panel(), "right");
        Ui.form(this, t("Create a guest account"), form,
                () -> services.accounts().register(email.getText(), new String(password.getPassword()), details.value()),
                () -> Ui.info(this, t("Account created. You can log in now.")));
    }
}
