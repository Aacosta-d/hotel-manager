package com.aacosta.hotel.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** White rounded panel with a colored strip on the left. */
final class Card extends JPanel {

    private final Color accent;

    Card(LayoutManager layout, Color accent) {
        super(layout);
        this.accent = accent;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(accent);
        g.fillRoundRect(0, 0, 24, getHeight() - 1, 14, 14);
        g.setColor(Color.WHITE);
        g.fillRoundRect(5, 0, getWidth() - 6, getHeight() - 1, 12, 12);
        g.setColor(Theme.LINE);
        g.drawRoundRect(5, 0, getWidth() - 6, getHeight() - 1, 12, 12);
        g.dispose();
    }
}
