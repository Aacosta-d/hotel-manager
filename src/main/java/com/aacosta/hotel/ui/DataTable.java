package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.service.ValidationException;
import java.awt.Color;
import java.awt.Component;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Read-only table that keeps the original objects, so screens never parse cell text. */
final class DataTable<T> extends JScrollPane {

    record Column<T>(String title, Function<T, Object> value, boolean number) {
        Column(String title, Function<T, Object> value) {
            this(title, value, false);
        }
    }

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
        for (int i = 0; i < columns.length; i++) {
            int alignment = columns[i].number() ? SwingConstants.RIGHT : SwingConstants.LEFT;
            table.getColumnModel().getColumn(i).setCellRenderer(renderer(alignment));
            table.getColumnModel().getColumn(i).setHeaderRenderer((t, value, selected, focus, row, column) -> {
                Component cell = t.getTableHeader().getDefaultRenderer()
                        .getTableCellRendererComponent(t, value, selected, focus, row, column);
                if (cell instanceof JLabel label) {
                    label.setHorizontalAlignment(alignment);
                }
                return cell;
            });
        }
        setViewportView(table);
        setBorder(BorderFactory.createEmptyBorder());
        getViewport().setBackground(Color.WHITE);
    }

    private static DefaultTableCellRenderer renderer(int alignment) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int column) {
                return super.getTableCellRendererComponent(t, value, selected, false, row, column);
            }
        };
        renderer.setHorizontalAlignment(alignment);
        return renderer;
    }

    void setRows(List<T> newRows) {
        rows = newRows;
        model.fireTableDataChanged();
        fitColumns();
    }

    /** Shares the width according to the longest text of each column. */
    private void fitColumns() {
        for (int column = 0; column < table.getColumnCount(); column++) {
            int longest = table.getColumnName(column).length();
            for (int row = 0; row < table.getRowCount(); row++) {
                longest = Math.max(longest, String.valueOf(table.getValueAt(row, column)).length());
            }
            table.getColumnModel().getColumn(column).setPreferredWidth(40 + Math.min(longest, 45) * 8);
        }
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
