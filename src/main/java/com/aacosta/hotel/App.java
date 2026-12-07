package com.aacosta.hotel;

import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.ui.LoginWindow;
import com.aacosta.hotel.ui.Theme;
import java.util.Locale;
import javax.swing.SwingUtilities;

public final class App {

    private App() { }

    public static void main(String[] args) {
        I18n.useSpanish(Locale.getDefault().getLanguage().equals("es"));
        Services services = new Services(Database.fromEnvironment());
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginWindow(services).setVisible(true);
        });
    }
}
