package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Occupancy;
import com.aacosta.hotel.model.Reservation;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.service.ValidationException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import net.miginfocom.swing.MigLayout;

/** Two weeks of occupancy and today's arrivals. */
final class FrontDeskPanel extends JPanel {

    private record Data(List<Room> rooms, List<Occupancy> items, int freeTonight) { }

    private final Services services;
    private final RoomChart chart = new RoomChart();
    private final JLabel summary = Ui.text(" ", Theme.MUTED);
    private final DataTable<Reservation> arrivals = Screens.reservationTable();
    private LocalDate start = LocalDate.now().minusDays(1);

    FrontDeskPanel(Services services) {
        super(new MigLayout("insets 24 28 20 28, fill, wrap", "[grow, fill]", "[]0[]14[fill]10[]18[]4[grow, fill]"));
        this.services = services;

        JPanel top = new JPanel(new MigLayout("insets 0, fillx", "[grow][]6[]6[]", "[]"));
        JButton back = Ui.button("‹", () -> move(start.minusWeeks(1)));
        JButton next = Ui.button("›", () -> move(start.plusWeeks(1)));
        back.setToolTipText(t("Previous week"));
        next.setToolTipText(t("Next week"));
        top.add(Ui.title(t("Front desk")));
        top.add(back);
        top.add(Ui.button(t("Today"), () -> move(LocalDate.now().minusDays(1))));
        top.add(next);

        JButton checkIn = Ui.primary(t("Check in"));
        checkIn.addActionListener(e -> {
            try {
                Reservation reservation = arrivals.selectedOne();
                Ui.run(checkIn, () -> services.reservations().checkIn(reservation), this::refresh);
            } catch (ValidationException error) {
                Ui.showError(this, error);
            }
        });
        JPanel arrivalsBar = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        arrivalsBar.add(Ui.heading(t("Arrivals today")));
        arrivalsBar.add(checkIn);

        JScrollPane scroll = new JScrollPane(chart);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(17);
        add(top);
        add(summary);
        add(scroll, "growx, hmin 150, hmax 392");
        add(new RoomChart.Legend(), "h 22!");
        add(arrivalsBar);
        add(arrivals, "grow, h 110:130:");
        refresh();
    }

    private void move(LocalDate newStart) {
        start = newStart;
        refresh();
    }

    private void refresh() {
        LocalDate from = start;
        LocalDate today = LocalDate.now();
        Ui.load(this, () -> new Data(services.rooms().all(),
                services.rooms().occupancy(new Stay(from, from.plusDays(RoomChart.DAYS))),
                services.rooms().available(new Stay(today, today.plusDays(1))).size()), data -> {
            chart.show(from, data.rooms(), data.items());
            revalidate();
            summary.setText(t("%d of %d rooms free tonight", data.freeTonight(), data.rooms().size()));
        });
        Ui.load(this, services.reservations()::arrivalsToday, arrivals::setRows);
    }
}
