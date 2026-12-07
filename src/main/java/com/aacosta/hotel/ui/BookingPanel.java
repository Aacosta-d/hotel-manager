package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.service.ValidationException;
import com.toedter.calendar.JDateChooser;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import net.miginfocom.swing.MigLayout;

/** Search free rooms, choose one or more and book them. */
final class BookingPanel extends JPanel {

    private final Services services;
    private final Guest guest;
    private final JDateChooser checkIn = Ui.datePicker(LocalDate.now());
    private final JDateChooser checkOut = Ui.datePicker(LocalDate.now().plusDays(1));
    private final JSpinner people = new JSpinner(new SpinnerNumberModel(2, 1, 50, 1));
    private final JLabel total = new JLabel();
    private final JButton book = Ui.primary(t("Book"));
    final DataTable<Room> table = new DataTable<>(
            new DataTable.Column<>("Room", Room::number),
            new DataTable.Column<>("Type", r -> r.type().name()),
            new DataTable.Column<>("Capacity", r -> r.type().capacity(), true),
            new DataTable.Column<>("Per night", r -> Ui.money(r.type().nightlyRate()), true),
            new DataTable.Column<>("Description", r -> r.type().description()));
    /** The dates of the list on screen. Editing the pickers without searching again does not change them. */
    private Stay searched;

    BookingPanel(Services services, Guest guest) {
        super(new MigLayout("insets 28, fill, wrap", "[grow, fill]", "[]2[]16[]12[grow, fill]12[]"));
        this.services = services;
        this.guest = guest;

        JPanel filters = new JPanel(new MigLayout("insets 0", "[]8[]18[]8[]18[]8[]18[]", "[]"));
        filters.add(new JLabel(t("Check-in")));
        filters.add(checkIn);
        filters.add(new JLabel(t("Check-out")));
        filters.add(checkOut);
        filters.add(new JLabel(t("People")));
        filters.add(people, "h 36!");
        filters.add(Ui.button(t("Search rooms"), this::search));

        JPanel footer = new JPanel(new MigLayout("insets 0, fillx", "[grow][]", "[]"));
        total.setFont(Theme.SEMIBOLD.deriveFont(17f));
        footer.add(total);
        footer.add(book);

        add(Ui.title(t("Book a stay")));
        add(Ui.text(t("Guest: %s. Hold Ctrl to choose several rooms.", guest.name()), Theme.MUTED));
        add(filters);
        add(table, "grow");
        add(footer);
        table.onSelection(this::updateTotal);
        book.addActionListener(e -> book());
        search();
    }

    private void search() {
        try {
            Stay stay = new Stay(Ui.date(checkIn), Ui.date(checkOut));
            Ui.load(this, () -> services.rooms().available(stay), rooms -> {
                searched = stay;
                table.setRows(rooms);
                updateTotal();
            });
        } catch (ValidationException error) {
            Ui.showError(this, error);
        }
    }

    private void updateTotal() {
        List<Room> rooms = table.selected();
        book.setEnabled(!rooms.isEmpty());
        total.setText(rooms.isEmpty() ? t("Select a room to see the total.")
                : t("%s · nights: %d · total: %s", Ui.dates(searched), searched.nights(), Ui.money(searched.priceFor(rooms))));
    }

    private void book() {
        Stay stay = searched;
        List<Room> rooms = table.selected();
        int count = (Integer) people.getValue();
        if (Ui.confirm(this, total.getText())) {
            Ui.run(book, () -> services.reservations().book(guest, stay, count,
                    rooms.stream().map(Room::id).collect(Collectors.toSet())), () -> {
                Ui.info(this, t("Reservation saved."));
                search();
            });
        }
    }
}
