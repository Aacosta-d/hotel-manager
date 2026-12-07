package com.aacosta.hotel.ui;

import com.aacosta.hotel.model.ReservationStatus;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Insets;
import java.util.Map;
import javax.swing.UIManager;

/** Colors and look and feel. */
public final class Theme {

    static final Color BROWN = new Color(0x3B2314);
    static final Color AMBER = new Color(0xF5B82E);
    static final Color CREAM = new Color(0xFFFAF2);
    static final Color MUTED = new Color(0x7A6657);
    static final Color LINE = new Color(0xE9DDCD);

    private static final Map<String, Color> STATES = Map.of(
            "Available", new Color(0x2E7D4F), "Reserved", new Color(0x9A6200), "Occupied", new Color(0x2F5F9E),
            "Maintenance", new Color(0xA33A2C));

    private Theme() { }

    public static void install() {
        FlatRobotoFont.install();
        FlatLaf.setPreferredFontFamily(FlatRobotoFont.FAMILY);
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#B87A00", "@foreground", "#3B2314"));
        FlatLightLaf.setup();
        UIManager.put("defaultFont", UIManager.getFont("defaultFont").deriveFont(14f));
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Button.margin", new Insets(7, 16, 7, 16));
        UIManager.put("TextField.margin", new Insets(7, 10, 7, 10));
        UIManager.put("PasswordField.margin", new Insets(7, 10, 7, 10));
        UIManager.put("Table.rowHeight", 40);
        UIManager.put("Table.cellMargins", new Insets(2, 12, 2, 12));
        UIManager.put("TableHeader.cellMargins", new Insets(2, 12, 2, 12));
        UIManager.put("TableHeader.background", new Color(0xF8EEDF));
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.selectionBackground", new Color(0xFCE9BD));
        UIManager.put("Table.selectionForeground", BROWN);
        UIManager.put("Table.selectionInactiveBackground", new Color(0xFCE9BD));
        UIManager.put("Table.selectionInactiveForeground", BROWN);
        UIManager.put("TableHeader.height", 36);
    }

    static Color status(ReservationStatus status) {
        return switch (status) {
            case PENDING -> state("Reserved");
            case CHECKED_IN -> state("Occupied");
            case CANCELLED -> state("Maintenance");
        };
    }

    static Color state(String state) {
        return STATES.get(state);
    }
}
