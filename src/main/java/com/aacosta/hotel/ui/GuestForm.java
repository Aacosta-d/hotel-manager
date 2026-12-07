package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.model.Gender;
import com.aacosta.hotel.model.Guest;
import com.toedter.calendar.JDateChooser;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Personal details, used both at sign-up and at the front desk. */
final class GuestForm {

    private final int id;
    private final JTextField name = new JTextField();
    private final JTextField phone = new JTextField();
    private final JTextField address = new JTextField();
    private final JComboBox<Gender> gender = Ui.combo(Gender.values());
    private final JDateChooser birthDate = Ui.datePicker(null);

    GuestForm(Guest guest) {
        id = guest == null ? 0 : guest.id();
        if (guest != null) {
            name.setText(guest.name());
            phone.setText(guest.phone());
            address.setText(guest.address());
            gender.setSelectedItem(guest.gender());
            Ui.setDate(birthDate, guest.birthDate());
        }
    }

    JPanel panel() {
        return Ui.fields(t("Full name"), name, t("Phone (10 digits)"), phone, t("Address"), address,
                t("Gender"), gender, t("Birth date"), birthDate);
    }

    Guest value() {
        return new Guest(id, name.getText().trim(), phone.getText().trim(), address.getText().trim(),
                (Gender) gender.getSelectedItem(), Ui.date(birthDate));
    }
}
