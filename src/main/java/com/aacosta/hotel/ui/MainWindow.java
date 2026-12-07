package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.User;
import java.awt.BorderLayout;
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
        setSize(1240, 820);
        setLocationRelativeTo(null);
        build();
    }

    private void build() {
        sidebar = new JPanel(new MigLayout("insets 24 14 18 14, wrap, filly", "[180!, fill]", ""));
        sidebar.setBackground(Theme.SURFACE);
        sections = new ButtonGroup();
        JLabel brand = Ui.heading("Hotel Manager");
        sidebar.add(brand, "gapleft 8, gapbottom 18");

        Screens screens = new Screens(services, user);
        switch (user.role()) {
            case GUEST -> {
                section("Book a stay", () -> new BookingPanel(services, guest));
                section("My reservations", () -> screens.reservations(() -> services.reservations().forGuest(guest)));
            }
            case RECEPTIONIST -> {
                section("Front desk", () -> new FrontDeskPanel(services));
                section("Guests", screens::guests);
                section("Reservations", () -> screens.reservations(services.reservations()::all));
            }
            case ADMIN -> {
                section("Front desk", () -> new FrontDeskPanel(services));
                section("Reservations", () -> screens.reservations(services.reservations()::all));
                section("Guests", screens::guests);
                section("Rooms", screens::rooms);
                section("Room types", screens::roomTypes);
                section("Maintenance", screens::maintenance);
                section("Accounts", screens::accounts);
            }
        }
        sidebar.add(Ui.text(user.email(), Theme.MUTED), "pushy, bottom, gapleft 8");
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
        button.putClientProperty("FlatLaf.style", "toolbar.selectedBackground: #DCEAE4; "
                + "toolbar.hoverBackground: #E8EEEB; toolbar.margin: 6,10,6,10");
        button.addItemListener(e -> button.setFont(button.isSelected() ? Theme.SEMIBOLD.deriveFont(15f) : null));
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
