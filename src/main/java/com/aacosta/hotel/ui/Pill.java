package com.aacosta.hotel.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** Rounded status label, tinted with the color of the state. */
final class Pill extends JLabel {

    Pill(String text, Color color) {
        super(text);
        setForeground(color);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        putClientProperty("FlatLaf.styleClass", "semibold");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = getForeground();
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 28));
        g.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g.dispose();
        super.paintComponent(graphics);
    }
}
