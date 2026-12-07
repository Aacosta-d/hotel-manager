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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import net.miginfocom.swing.MigLayout;

/** Front desk: the state of every room on a date, and today's arrivals. */
final class TodayPanel extends JPanel {

    private final Services services;
    private final JDateChooser day = Ui.datePicker(LocalDate.now());
    private final JPanel board = new JPanel(new MigLayout("insets 0, wrap 4, fillx", "[grow, fill, sg]", ""));
    private final DataTable<Reservation> arrivals = Screens.reservationTable();

    TodayPanel(Services services) {
        super(new MigLayout("insets 28, fill, wrap 2", "[grow, fill][]", "[]16[grow 55, fill]20[]8[grow 45, fill]"));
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
        add(scroll, "span, grow, hmin 170");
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
        for (RoomDay item : rooms) {
            JPanel card = new JPanel(new MigLayout("insets 12 14 12 14, wrap 2, fillx", "[]push[]", "[]2[]"));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createLineBorder(Theme.LINE));
            JLabel number = new JLabel(item.room().number());
            number.putClientProperty("FlatLaf.styleClass", "h2");
            JLabel state = Ui.text(t(item.state()), Theme.state(item.state()));
            state.putClientProperty("FlatLaf.styleClass", "semibold");
            card.add(number);
            card.add(state);
            card.add(Ui.text(item.room().type().name(), Theme.MUTED), "span");
            board.add(card);
        }
        board.revalidate();
        board.repaint();
    }
}
