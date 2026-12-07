package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.Services;
import com.aacosta.hotel.model.Guest;
import com.aacosta.hotel.model.Maintenance;
import com.aacosta.hotel.model.Reservation;
import com.aacosta.hotel.model.Role;
import com.aacosta.hotel.model.Room;
import com.aacosta.hotel.model.RoomType;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.model.User;
import com.toedter.calendar.JDateChooser;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/** The screens that are a table with a few actions. */
final class Screens {

    private final Services services;
    private final User user;

    Screens(Services services, User user) {
        this.services = services;
        this.user = user;
    }

    static DataTable<Reservation> reservationTable() {
        return new DataTable<>(
                new DataTable.Column<>("Guest", Reservation::guestName),
                new DataTable.Column<>("Rooms", Reservation::rooms),
                new DataTable.Column<>("Dates", r -> Ui.dates(r.stay())),
                new DataTable.Column<>("People", Reservation::people),
                new DataTable.Column<>("Total", r -> Ui.money(r.total())),
                new DataTable.Column<>("Status", r -> new DataTable.Status(Ui.label(r.status()), Theme.status(r.status()))));
    }

    JComponent reservations(Callable<List<Reservation>> source) {
        Page<Reservation> page = new Page<>(user.role() == Role.GUEST ? "My reservations" : "Reservations", reservationTable());
        JButton[] cancel = new JButton[1];
        cancel[0] = page.action("Cancel reservation", false, () -> {
            Reservation item = page.table.selectedOne();
            if (Ui.confirm(page, t("Cancel the reservation of %s?", item.guestName()))) {
                Ui.run(cancel[0], () -> services.reservations().cancel(item), page::refresh);
            }
        });
        page.source(source);
        return page;
    }

    JComponent guests() {
        Page<Guest> page = new Page<>("Guests", new DataTable<>(
                new DataTable.Column<>("Full name", Guest::name),
                new DataTable.Column<>("Phone", Guest::phone),
                new DataTable.Column<>("Address", Guest::address),
                new DataTable.Column<>("Gender", g -> Ui.label(g.gender())),
                new DataTable.Column<>("Birth date", Guest::birthDate)));
        JTextField search = new JTextField();
        search.putClientProperty("JTextField.placeholderText", t("Name or phone"));
        Runnable find = () -> {
            String text = search.getText();
            page.source(() -> services.guests().search(text));
        };
        search.addActionListener(e -> find.run());
        page.addToolbar(search, "w 220!");
        page.action("Search", false, find);
        page.action("New reservation", true, () -> {
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(page), t("New reservation"));
            dialog.setModal(true);
            dialog.add(new BookingPanel(services, page.table.selectedOne()), BorderLayout.CENTER);
            dialog.setSize(900, 560);
            dialog.setLocationRelativeTo(page);
            dialog.setVisible(true);
        });
        page.action("Add guest", false, () -> editGuest(page, null));
        page.action("Edit", false, () -> editGuest(page, page.table.selectedOne()));
        find.run();
        return page;
    }

    private void editGuest(Page<Guest> page, Guest guest) {
        GuestForm form = new GuestForm(guest);
        Ui.form(page, t("Guest"), form.panel(), () -> services.guests().save(form.value()), page::refresh);
    }

    JComponent rooms() {
        Page<Room> page = new Page<>("Rooms", new DataTable<>(
                new DataTable.Column<>("Room", Room::number),
                new DataTable.Column<>("Type", r -> r.type().name()),
                new DataTable.Column<>("Capacity", r -> r.type().capacity()),
                new DataTable.Column<>("Per night", r -> Ui.money(r.type().nightlyRate()))));
        page.action("Add room", true, () -> editRoom(page, null));
        page.action("Edit", false, () -> editRoom(page, page.table.selectedOne()));
        page.source(services.rooms()::all);
        return page;
    }

    private void editRoom(Page<Room> page, Room room) {
        Ui.load(page, services.rooms()::types, types -> {
            JTextField number = new JTextField(room == null ? "" : room.number());
            JComboBox<RoomType> type = new JComboBox<>(types.toArray(RoomType[]::new));
            if (room != null) {
                type.setSelectedItem(room.type());
            }
            Ui.form(page, t("Room"), Ui.fields(t("Number"), number, t("Type"), type),
                    () -> services.rooms().saveRoom(room == null ? 0 : room.id(), number.getText(), (RoomType) type.getSelectedItem()),
                    page::refresh);
        });
    }

    JComponent roomTypes() {
        Page<RoomType> page = new Page<>("Room types", new DataTable<>(
                new DataTable.Column<>("Name", RoomType::name),
                new DataTable.Column<>("Capacity", RoomType::capacity),
                new DataTable.Column<>("Per night", r -> Ui.money(r.nightlyRate())),
                new DataTable.Column<>("Description", RoomType::description)));
        page.action("Add type", true, () -> editType(page, new RoomType(0, "", 2, new BigDecimal("1000"), "")));
        page.action("Edit", false, () -> editType(page, page.table.selectedOne()));
        page.source(services.rooms()::types);
        return page;
    }

    private void editType(Page<RoomType> page, RoomType type) {
        JTextField name = new JTextField(type.name());
        JSpinner capacity = new JSpinner(new SpinnerNumberModel(type.capacity(), 1, 20, 1));
        JSpinner rate = new JSpinner(new SpinnerNumberModel(type.nightlyRate(), new BigDecimal("1"), new BigDecimal("1000000"), new BigDecimal("50")));
        rate.setEditor(new JSpinner.NumberEditor(rate, "#,##0.00"));
        JTextField description = new JTextField(type.description());
        Ui.form(page, t("Room type"), Ui.fields(t("Name"), name, t("Capacity"), capacity, t("Per night"), rate, t("Description"), description),
                () -> services.rooms().saveType(new RoomType(type.id(), name.getText().trim(), (Integer) capacity.getValue(),
                        new BigDecimal(rate.getValue().toString()), description.getText().trim())), page::refresh);
    }

    JComponent maintenance() {
        Page<Maintenance> page = new Page<>("Maintenance", new DataTable<>(
                new DataTable.Column<>("Room", Maintenance::roomNumber),
                new DataTable.Column<>("Dates", m -> Ui.dates(m.dates())),
                new DataTable.Column<>("Reason", Maintenance::reason)));
        page.action("Schedule", true, () -> Ui.load(page, services.rooms()::all, rooms -> {
            JComboBox<Room> room = new JComboBox<>(rooms.toArray(Room[]::new));
            JDateChooser start = Ui.datePicker(LocalDate.now());
            JDateChooser end = Ui.datePicker(LocalDate.now().plusDays(1));
            JTextField reason = new JTextField();
            Ui.form(page, t("Maintenance"), Ui.fields(t("Room"), room, t("From"), start, t("Available again"), end, t("Reason"), reason),
                    () -> services.rooms().scheduleMaintenance((Room) room.getSelectedItem(), new Stay(Ui.date(start), Ui.date(end)), reason.getText()),
                    page::refresh);
        }));
        JButton[] remove = new JButton[1];
        remove[0] = page.action("Remove", false, () -> {
            Maintenance item = page.table.selectedOne();
            Ui.run(remove[0], () -> services.rooms().removeMaintenance(item), page::refresh);
        });
        page.source(services.rooms()::maintenance);
        return page;
    }

    JComponent accounts() {
        Page<User> page = new Page<>("Accounts", new DataTable<>(
                new DataTable.Column<>("Email", User::email),
                new DataTable.Column<>("Role", u -> Ui.label(u.role())),
                new DataTable.Column<>("Status", u -> new DataTable.Status(
                        t(u.active() ? "Active" : "Inactive"), Theme.state(u.active() ? "Available" : "Maintenance")))));
        page.action("Add staff", true, () -> {
            JTextField email = new JTextField();
            JPasswordField password = new JPasswordField();
            JComboBox<Role> role = Ui.combo(new Role[] {Role.RECEPTIONIST, Role.ADMIN});
            Ui.form(page, t("Add staff"), Ui.fields(t("Email"), email, t("Password (8+)"), password, t("Role"), role),
                    () -> services.accounts().createStaff(email.getText(), new String(password.getPassword()), (Role) role.getSelectedItem()),
                    page::refresh);
        });
        JButton[] toggle = new JButton[1];
        toggle[0] = page.action("Activate / deactivate", false, () -> {
            User item = page.table.selectedOne();
            Ui.run(toggle[0], () -> services.accounts().setActive(item, !item.active(), user), page::refresh);
        });
        page.action("Reset password", false, () -> {
            User item = page.table.selectedOne();
            JPasswordField password = new JPasswordField();
            Ui.form(page, item.email(), Ui.fields(t("Password (8+)"), password),
                    () -> services.accounts().resetPassword(item, new String(password.getPassword())),
                    () -> Ui.info(page, t("Password changed.")));
        });
        page.source(services.accounts()::all);
        return page;
    }
}
