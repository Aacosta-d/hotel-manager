package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.I18n;
import com.aacosta.hotel.model.Stay;
import com.aacosta.hotel.service.ValidationException;
import com.toedter.calendar.JDateChooser;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import net.miginfocom.swing.MigLayout;

/** Small building blocks shared by the screens. */
final class Ui {

    @FunctionalInterface
    interface Action {
        void run() throws Exception;
    }

    private Ui() { }

    /** Runs database work in the background, so the window never freezes, and then updates the screen. */
    static <T> void load(Component parent, Callable<T> work, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    showError(parent, e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** Same as load, with the button disabled meanwhile to avoid double clicks. */
    static void run(JButton button, Action work, Runnable onSuccess) {
        button.setEnabled(false);
        load(button, () -> {
            try {
                work.run();
                return true;
            } finally {
                javax.swing.SwingUtilities.invokeLater(() -> button.setEnabled(true));
            }
        }, done -> onSuccess.run());
    }

    static void showError(Component parent, Throwable error) {
        String message;
        if (error instanceof ValidationException) {
            message = error.getLocalizedMessage();
        } else if (error instanceof SQLIntegrityConstraintViolationException) {
            message = t("That record already exists.");
        } else if (error instanceof SQLException e && e.getSQLState() != null && e.getSQLState().startsWith("08")) {
            message = t("Cannot reach the database. Is it running?");
        } else {
            error.printStackTrace();
            message = t("Something went wrong. Please try again.");
        }
        JOptionPane.showMessageDialog(parent, message, t("Please check"), JOptionPane.WARNING_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, t("Done"), JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirm(Component parent, String question) {
        return dialog(parent, t("Please confirm"), new JLabel(question), t("Yes"), t("No"));
    }

    /** Shows a form and keeps it open until it is saved or cancelled, so mistakes don't lose what was typed. */
    static void form(Component parent, String title, JComponent form, Action save, Runnable onSaved) {
        if (!dialog(parent, title, form, t("Save"), t("Cancel"))) {
            return;
        }
        load(parent, () -> {
            try {
                save.run();
                return null;
            } catch (Exception e) {
                return e;
            }
        }, error -> {
            if (error == null) {
                onSaved.run();
            } else {
                showError(parent, (Throwable) error);
                form(parent, title, form, save, onSaved);
            }
        });
    }

    private static boolean dialog(Component parent, String title, JComponent content, String yes, String no) {
        Object[] options = {yes, no};
        return JOptionPane.showOptionDialog(parent, content, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, yes) == 0;
    }

    /** Two-column form from label, field, label, field... */
    static JPanel fields(Object... labelsAndFields) {
        JPanel panel = new JPanel(new MigLayout("insets 4, wrap 2", "[right][260!, fill]", "[]10[]"));
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            panel.add(new JLabel((String) labelsAndFields[i]));
            panel.add((Component) labelsAndFields[i + 1]);
        }
        return panel;
    }

    static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    static JButton primary(String text) {
        JButton button = new JButton(text);
        button.setBackground(Theme.GREEN);
        button.setForeground(Color.WHITE);
        button.setFont(Theme.SEMIBOLD.deriveFont(15f));
        return button;
    }

    static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SEMIBOLD.deriveFont(26f));
        return label;
    }

    static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SEMIBOLD.deriveFont(18f));
        return label;
    }

    static JLabel text(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        return label;
    }

    static JButton languageSwitch(Runnable rebuild) {
        return button(I18n.isSpanish() ? "English" : "Español", () -> {
            I18n.useSpanish(!I18n.isSpanish());
            rebuild.run();
        });
    }

    static <E extends Enum<E>> JComboBox<E> combo(E[] values) {
        JComboBox<E> combo = new JComboBox<>(values);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v == null ? "" : label((Enum<?>) v), i, s, f);
            }
        });
        return combo;
    }

    /** CHECKED_IN becomes "Checked in". */
    static String label(Enum<?> value) {
        String words = value.name().replace('_', ' ').toLowerCase(Locale.ROOT);
        return t(Character.toUpperCase(words.charAt(0)) + words.substring(1));
    }

    static JDateChooser datePicker(LocalDate value) {
        JDateChooser picker = new JDateChooser();
        picker.setLocale(I18n.locale());
        picker.setDateFormatString("dd MMM yyyy");
        picker.setPreferredSize(new Dimension(150, 36));
        setDate(picker, value);
        return picker;
    }

    static void setDate(JDateChooser picker, LocalDate value) {
        picker.setDate(value == null ? null : Date.from(value.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    static LocalDate date(JDateChooser picker) {
        return picker.getDate() == null ? null
                : picker.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    static String dates(Stay stay) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd MMM", I18n.locale());
        return stay.checkIn().format(format) + " – " + stay.checkOut().format(format);
    }

    static String money(BigDecimal amount) {
        return NumberFormat.getCurrencyInstance(Locale.of("es", "MX")).format(amount);
    }
}
