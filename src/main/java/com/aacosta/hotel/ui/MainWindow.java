package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.User;
import java.awt.BorderLayout;
import java.awt.Color;
import java.util.function.Supplier;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import net.miginfocom.swing.MigLayout;

/** Sidebar plus the current screen. The sections depend on the role. */
public final class MainWindow extends JFrame {

    private final Services services;
    private final User user;
    private final Guest guest;
    private final JPanel screen = new JPanel(new BorderLayout());
    private JPanel sidebar;
    private ButtonGroup sections;

    public MainWindow(Services services, User user, Guest guest) {
        super("Hotel Manager");
        this.services = services;
        this.user = user;
        this.guest = guest;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        sidebar = new JPanel(new MigLayout("insets 24 14 18 14, wrap, filly", "[180!, fill]", ""));
        sidebar.setBackground(Theme.BROWN);
        sections = new ButtonGroup();
        JLabel brand = new JLabel("Hotel Manager");
        brand.putClientProperty("FlatLaf.styleClass", "h2");
        brand.setForeground(Theme.AMBER);
        sidebar.add(brand, "gapleft 8, gapbottom 18");

        Screens screens = new Screens(services, user);
        switch (user.role()) {
            case GUEST -> {
                section("Book a stay", () -> new BookingPanel(services, guest));
                section("My reservations", () -> screens.reservations(() -> services.reservations().forGuest(guest)));
            }
            case RECEPTIONIST -> {
                section("Today", () -> new TodayPanel(services));
                section("Guests", screens::guests);
                section("Reservations", () -> screens.reservations(services.reservations()::all));
            }
            case ADMIN -> {
                section("Today", () -> new TodayPanel(services));
                section("Reservations", () -> screens.reservations(services.reservations()::all));
                section("Guests", screens::guests);
                section("Rooms", screens::rooms);
                section("Room types", screens::roomTypes);
                section("Maintenance", screens::maintenance);
                section("Accounts", screens::accounts);
            }
        }
        sidebar.add(Ui.text(user.email(), new Color(0xD9C8B8)), "pushy, bottom, gapleft 8");
        sidebar.add(Ui.languageSwitch(this::build));
        sidebar.add(Ui.button(t("Log out"), () -> {
            new LoginWindow(services).setVisible(true);
            dispose();
        }));

        JPanel content = new JPanel(new BorderLayout());
        content.add(sidebar, BorderLayout.WEST);
        content.add(screen);
        setContentPane(content);
        revalidate();
    }

    /** Opens a section by its position in the sidebar. */
    void open(int index) {
        java.util.Collections.list(sections.getElements()).get(index).doClick(0);
    }

    private void section(String title, Supplier<JComponent> factory) {
        JToggleButton button = new JToggleButton(t(title));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.putClientProperty("JButton.buttonType", "toolBarButton");
        button.putClientProperty("FlatLaf.style", "toolbar.selectedBackground: #F5B82E; "
                + "toolbar.hoverBackground: #5A3A25; toolbar.margin: 8,10,8,10");
        button.setForeground(Color.WHITE);
        button.addItemListener(e -> button.setForeground(button.isSelected() ? Theme.BROWN : Color.WHITE));
        button.addActionListener(e -> {
            screen.removeAll();
            screen.add(factory.get());
            screen.revalidate();
            screen.repaint();
        });
        boolean first = sections.getButtonCount() == 0;
        sections.add(button);
        sidebar.add(button);
        if (first) {
            button.doClick(0);
        }
    }
}
