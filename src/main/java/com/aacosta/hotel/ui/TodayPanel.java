package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Reservation;
import com.aacosta.hotel.model.RoomDay;
import com.aacosta.hotel.service.ValidationException;
import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import net.miginfocom.swing.MigLayout;

/** Front desk: the state of every room on a date, and today's arrivals. */
final class TodayPanel extends JPanel {

    private final Services services;
    private final JDateChooser day = Ui.datePicker(LocalDate.now());
    private final JPanel board = new JPanel(new MigLayout("insets 0, gap 12, wrap 4, fillx", "[grow, fill, sg]", ""));
    private final JPanel summary = new JPanel(new MigLayout("insets 0", "[]8[]", ""));
    private final DataTable<Reservation> arrivals = Screens.reservationTable();

    TodayPanel(Services services) {
        super(new MigLayout("insets 28, fill, wrap 2", "[grow, fill][]", "[]8[]16[fill]24[]8[grow, fill]"));
        this.services = services;
        day.addPropertyChangeListener("date", e -> refresh());
        JButton checkIn = Ui.primary(t("Check in"));
        checkIn.addActionListener(e -> {
            try {
                Reservation reservation = arrivals.selectedOne();
                Ui.run(checkIn, () -> services.reservations().checkIn(reservation), this::refresh);
            } catch (ValidationException error) {
                Ui.showError(this, error);
            }
        });
        JScrollPane scroll = new JScrollPane(board);
        scroll.setBorder(null);
        JLabel heading = new JLabel(t("Arrivals today"));
        heading.putClientProperty("FlatLaf.styleClass", "h3");

        add(Ui.title(t("Room status")));
        add(day);
        add(summary, "span");
        add(scroll, "span, grow, hmin 180, hmax 280");
        add(heading);
        add(checkIn, "right");
        add(arrivals, "span, grow, h 100:160:");
        refresh();
    }

    private void refresh() {
        LocalDate date = Ui.date(day);
        if (date != null) {
            Ui.load(this, () -> services.rooms().statusOn(date), this::showRooms);
        }
        Ui.load(this, services.reservations()::arrivalsToday, arrivals::setRows);
    }

    private void showRooms(List<RoomDay> rooms) {
        board.removeAll();
        summary.removeAll();
        for (String state : List.of("Available", "Reserved", "Occupied", "Maintenance")) {
            long count = rooms.stream().filter(r -> r.state().equals(state)).count();
            summary.add(new Pill(count + "  " + t(state), Theme.state(state)));
        }
        summary.revalidate();
        for (RoomDay item : rooms) {
            Color color = Theme.state(item.state());
            JPanel card = new Card(new MigLayout("insets 14 20 14 14, wrap 2, fillx", "[]push[]", "[]4[]"), color);
            JLabel number = new JLabel(item.room().number());
            number.putClientProperty("FlatLaf.styleClass", "h2");
            card.add(number);
            card.add(new Pill(t(item.state()), color));
            card.add(Ui.text(item.room().type().name(), Theme.MUTED), "span");
            board.add(card);
        }
        board.revalidate();
        board.repaint();
    }
}
