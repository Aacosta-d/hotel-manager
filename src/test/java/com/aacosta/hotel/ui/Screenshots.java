package com.aacosta.hotel.ui;

import com.aacosta.hotel.I18n;
import com.aacosta.hotel.Services;
import com.aacosta.hotel.db.Database;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.User;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Draws the README images from the demo data, in both languages, without opening windows. */
public final class Screenshots {

    public static void main(String[] args) throws Exception {
        Services services = new Services(Database.fromEnvironment());
        User desk = services.accounts().logIn("desk@hotel.test", "demo1234");
        User guest = services.accounts().logIn("guest@hotel.test", "demo1234");
        User admin = services.accounts().logIn("admin@hotel.test", "demo1234");
        var profile = services.guests().forUser(guest);
        SwingUtilities.invokeAndWait(Theme::install);
        for (boolean spanish : new boolean[] {false, true}) {
            I18n.useSpanish(spanish);
            String suffix = spanish ? "-es.png" : "-en.png";
            save("login" + suffix, () -> new LoginWindow(services));
            save("guest-booking" + suffix, () -> open(services, guest, profile, 0));
            save("guest-reservations" + suffix, () -> open(services, guest, profile, 1));
            save("desk-occupancy" + suffix, () -> open(services, desk, null, 0));
            save("desk-guests" + suffix, () -> open(services, desk, null, 1));
            save("admin-reservations" + suffix, () -> open(services, admin, null, 1));
            save("admin-rooms" + suffix, () -> open(services, admin, null, 3));
            save("admin-room-types" + suffix, () -> open(services, admin, null, 4));
            save("admin-maintenance" + suffix, () -> open(services, admin, null, 5));
            save("admin-accounts" + suffix, () -> open(services, admin, null, 6));
        }
        System.exit(0);
    }

    private static JFrame open(Services services, User user, Guest profile, int section) {
        MainWindow window = new MainWindow(services, user, profile);
        window.open(section);
        return window;
    }

    private static void save(String name, Supplier<JFrame> factory) throws Exception {
        JFrame[] frame = new JFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            frame[0] = factory.get();
            frame[0].addNotify();
            frame[0].validate();
        });
        Thread.sleep(1500);
        SwingUtilities.invokeAndWait(() -> {
            BookingPanel booking = find(frame[0], BookingPanel.class);
            if (booking != null) {
                booking.table.select(1, 2);
            }
            frame[0].validate();
            Container content = frame[0].getContentPane();
            BufferedImage image = new BufferedImage(content.getWidth() * 2, content.getHeight() * 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.scale(2, 2);
            content.paint(g);
            g.dispose();
            try {
                ImageIO.write(image, "png", new File("docs", name));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            frame[0].dispose();
        });
    }

    private static <T> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            T found = child instanceof Container c ? find(c, type) : null;
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
