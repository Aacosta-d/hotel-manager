package com.aacosta.hotel.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** Login side panel: a hotel at night, with some of its windows lit. */
final class HotelArt extends JPanel {

    private static final Color WALL = new Color(0x5A3A25);
    private static final Color DARK_WINDOW = new Color(0x45291A);
    private static final int COLUMNS = 5;
    private static final int FLOORS = 4;

    HotelArt(LayoutManager layout) {
        super(layout);
        setBackground(Theme.BROWN);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = 244;
        int height = 236;
        int left = (getWidth() - width) / 2;
        int top = getHeight() - height;
        g.setColor(WALL);
        g.fillRect(left, top, width, height);
        g.fillRect(left - 10, top - 10, width + 20, 10);
        for (int floor = 0; floor < FLOORS; floor++) {
            for (int column = 0; column < COLUMNS; column++) {
                boolean lit = (floor * 3 + column * 2) % 5 < 2;
                g.setColor(lit ? Theme.AMBER : DARK_WINDOW);
                g.fillRoundRect(left + 20 + column * 44, top + 18 + floor * 42, 28, 28, 4, 4);
            }
        }
        g.setColor(Theme.AMBER);
        g.fillRoundRect(left + width / 2 - 18, getHeight() - 40, 36, 60, 10, 10);
        g.dispose();
    }
}
