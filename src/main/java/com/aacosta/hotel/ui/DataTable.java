package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.service.ValidationException;
import java.awt.Color;
import java.awt.Component;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import net.miginfocom.swing.MigLayout;

/** Read-only table that keeps the original objects, so screens never parse cell text. */
final class DataTable<T> extends JScrollPane {

    record Column<T>(String title, Function<T, Object> value) { }

    /** A cell value drawn as a colored pill. */
    record Status(String text, Color color) { }

    private final JTable table;
    private final AbstractTableModel model;
    private List<T> rows = List.of();

    @SafeVarargs
    DataTable(Column<T>... columns) {
        model = new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return rows.size();
            }

            @Override
            public int getColumnCount() {
                return columns.length;
            }

            @Override
            public String getColumnName(int column) {
                return t(columns[column].title());
            }

            @Override
            public Object getValueAt(int row, int column) {
                return columns[column].value().apply(rows.get(row));
            }
        };
        table = new JTable(model);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int column) {
                if (value instanceof Status status) {
                    JPanel cell = new JPanel(new MigLayout("insets 0 10 0 10, filly", "[]", "[center]"));
                    cell.setBackground(selected ? t.getSelectionBackground() : t.getBackground());
                    cell.add(new Pill(status.text(), status.color()));
                    return cell;
                }
                return super.getTableCellRendererComponent(t, value, selected, false, row, column);
            }
        });
        if (table.getTableHeader().getDefaultRenderer() instanceof JLabel header) {
            header.setHorizontalAlignment(SwingConstants.LEADING);
        }
        setViewportView(table);
        setBorder(BorderFactory.createLineBorder(Theme.LINE));
        getViewport().setBackground(Color.WHITE);
    }

    void setRows(List<T> newRows) {
        rows = newRows;
        model.fireTableDataChanged();
    }

    List<T> selected() {
        return java.util.Arrays.stream(table.getSelectedRows()).mapToObj(rows::get).toList();
    }

    T selectedOne() {
        List<T> selected = selected();
        if (selected.size() != 1) {
            throw new ValidationException("Select one row first.");
        }
        return selected.get(0);
    }

    void onSelection(Runnable action) {
        table.getSelectionModel().addListSelectionListener(e -> action.run());
    }

    void select(int first, int last) {
        table.setRowSelectionInterval(first, last);
    }
}
