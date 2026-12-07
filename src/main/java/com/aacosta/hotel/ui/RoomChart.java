package com.aacosta.hotel.ui;

import static com.aacosta.hotel.I18n.t;

import com.aacosta.hotel.I18n;
import com.aacosta.hotel.model.Occupancy;
import com.aacosta.hotel.model.Room;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.ToolTipManager;

/**
 * Occupancy chart: one row per room, one column per night. Bars start and end at midday, so a departure
 * and an arrival on the same day sit side by side. Each state has its own fill, not only its own color.
 */
final class RoomChart extends JComponent {

    static final int DAYS = 14;
    private static final int HEADER = 48;
    private static final int ROW = 34;
    private static final int LABELS = 132;
    private static final Color WEEKEND = new Color(0xF7F9F8);

    private List<Room> rooms = List.of();
    private List<Occupancy> items = List.of();
    private LocalDate start = LocalDate.now();

    RoomChart() {
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    void show(LocalDate newStart, List<Room> newRooms, List<Occupancy> newItems) {
        start = newStart;
        rooms = newRooms;
        items = newItems;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(800, HEADER + rooms.size() * ROW + 1);
    }

    private double dayWidth() {
        return (getWidth() - LABELS) / (double) DAYS;
    }

    private int x(double day) {
        return LABELS + (int) Math.round(Math.max(0, Math.min(DAYS, day)) * dayWidth());
    }

    private Rectangle bar(Occupancy item) {
        int row = 0;
        while (row < rooms.size() && rooms.get(row).id() != item.roomId()) {
            row++;
        }
        int left = x(ChronoUnit.DAYS.between(start, item.dates().checkIn()) + 0.5);
        int right = x(ChronoUnit.DAYS.between(start, item.dates().checkOut()) + 0.5);
        return new Rectangle(left + 1, HEADER + row * ROW + 5, right - left - 3, ROW - 10);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        return items.stream().filter(i -> bar(i).contains(event.getPoint())).findFirst()
                .map(i -> i.label() + " · " + Ui.dates(i.dates()) + " · " + Ui.label(i.state())).orElse(null);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int bottom = HEADER + rooms.size() * ROW;
        for (int day = 0; day < DAYS; day++) {
            paintDay(g, day, bottom);
        }
        for (int row = 0; row < rooms.size(); row++) {
            Room room = rooms.get(row);
            int y = HEADER + row * ROW;
            g.setColor(Theme.LINE);
            g.drawLine(0, y + ROW, getWidth(), y + ROW);
            g.setColor(Theme.INK);
            g.setFont(Theme.SEMIBOLD.deriveFont(15f));
            g.drawString(room.number(), 0, y + 22);
            g.setColor(Theme.MUTED);
            g.setFont(getFont().deriveFont(14f));
            g.drawString(clip(g, room.type().name(), LABELS - 50), 42, y + 22);
        }
        g.setColor(Theme.MUTED);
        g.drawLine(0, HEADER, getWidth(), HEADER);
        items.forEach(item -> paintBar(g, bar(item), item.label(), item.state()));
        g.dispose();
    }

    private void paintDay(Graphics2D g, int day, int bottom) {
        LocalDate date = start.plusDays(day);
        boolean today = date.equals(LocalDate.now());
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            g.setColor(WEEKEND);
            g.fillRect(x(day), HEADER, x(day + 1) - x(day), bottom - HEADER);
        }
        g.setColor(Theme.LINE);
        g.drawLine(x(day), HEADER, x(day), bottom);
        String name = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, I18n.locale());
        g.setColor(today ? Theme.GREEN : Theme.MUTED);
        g.setFont(getFont().deriveFont(13f));
        g.drawString(name, x(day) + 6, 16);
        g.setColor(today ? Theme.GREEN : Theme.INK);
        g.setFont(Theme.SEMIBOLD.deriveFont(17f));
        g.drawString(String.valueOf(date.getDayOfMonth()), x(day) + 6, 36);
        if (today) {
            g.fillRect(x(day), HEADER - 3, x(day + 1) - x(day), 3);
        }
    }

    static void paintBar(Graphics2D g, Rectangle r, String label, Occupancy.State state) {
        if (r.width <= 0) {
            return;
        }
        Shape clip = g.getClip();
        g.clip(r);
        g.setColor(switch (state) {
            case OCCUPIED -> Theme.GREEN;
            case RESERVED -> Theme.GREEN_SOFT;
            case MAINTENANCE -> Theme.SURFACE;
        });
        g.fill(r);
        if (state == Occupancy.State.MAINTENANCE) {
            g.setColor(new Color(0xCFD7D3));
            g.setStroke(new BasicStroke(1.5f));
            for (int x = r.x - r.height; x < r.x + r.width; x += 7) {
                g.drawLine(x, r.y + r.height, x + r.height, r.y);
            }
        }
        g.setClip(clip);
        if (label.isEmpty() || r.width < 30) {
            return;
        }
        g.setFont(Theme.SEMIBOLD.deriveFont(13f));
        String text = clip(g, label, r.width - 14);
        if (state == Occupancy.State.MAINTENANCE) {
            g.setColor(Theme.SURFACE);
            g.fillRect(r.x + 4, r.y + 2, g.getFontMetrics().stringWidth(text) + 6, r.height - 4);
        }
        g.setColor(state == Occupancy.State.OCCUPIED ? Color.WHITE : Theme.INK);
        g.drawString(text, r.x + 7, r.y + r.height / 2 + 5);
    }

    private static String clip(Graphics2D g, String text, int width) {
        String result = text;
        while (result.length() > 1 && g.getFontMetrics().stringWidth(result) > width) {
            result = result.substring(0, result.length() - (result.endsWith("…") ? 2 : 1)).stripTrailing() + "…";
        }
        return result;
    }

    /** Explains the three fills. */
    static final class Legend extends JComponent {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(330, 22);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int x = 0;
            for (Occupancy.State state : Occupancy.State.values()) {
                paintBar(g, new Rectangle(x, 4, 20, 14), "", state);
                g.setColor(Theme.MUTED);
                g.setFont(getFont().deriveFont(14f));
                String text = t(Ui.label(state));
                g.drawString(text, x + 27, 16);
                x += 27 + g.getFontMetrics().stringWidth(text) + 20;
            }
            g.dispose();
        }
    }
}
