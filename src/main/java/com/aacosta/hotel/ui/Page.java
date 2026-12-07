package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.service.ValidationException;
import java.awt.Component;
import java.util.List;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

/** A screen with a title, some buttons and one table. */
class Page<T> extends JPanel {

    final DataTable<T> table;
    private final JPanel actions = new JPanel(new MigLayout("insets 0", "", "[]"));
    private Callable<List<T>> source;

    Page(String title, DataTable<T> table) {
        super(new MigLayout("insets 24 28 20 28, fill, wrap", "[grow, fill]", "[]14[]12[grow, fill]"));
        this.table = table;
        add(Ui.title(t(title)));
        add(actions);
        add(table, "grow");
    }

    /** Adds a button; validation problems, such as no selected row, are shown to the user. */
    JButton action(String text, boolean main, Runnable work) {
        JButton button = main ? Ui.primary(t(text)) : new JButton(t(text));
        button.addActionListener(e -> {
            try {
                work.run();
            } catch (ValidationException error) {
                Ui.showError(this, error);
            }
        });
        actions.add(button);
        return button;
    }

    void addToolbar(Component component, String constraints) {
        actions.add(component, constraints);
    }

    void source(Callable<List<T>> newSource) {
        source = newSource;
        refresh();
    }

    void refresh() {
        Ui.load(this, source, table::setRows);
    }
}
