package com.aacosta.hotel.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.io.IOException;
import java.util.Map;
import javax.swing.UIManager;

/** Neutral surfaces and one green, used only for the main action, the selection and occupied rooms. */
public final class Theme {

    static final Color INK = new Color(0x1D2723);
    static final Color MUTED = new Color(0x5B6862);
    static final Color LINE = new Color(0xDDE3E0);
    static final Color SURFACE = new Color(0xF3F6F4);
    static final Color GREEN = new Color(0x1E5B47);
    static final Color GREEN_SOFT = new Color(0xDCEAE4);
    static final Font SEMIBOLD = load("Semibold");
    private static final Font REGULAR = load("Regular");

    private Theme() { }

    public static void install() {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#1E5B47", "@foreground", "#1D2723", "@background", "#FFFFFF"));
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new javax.swing.plaf.FontUIResource(REGULAR.deriveFont(15f)));
        UIManager.put("Component.arc", 4);
        UIManager.put("Button.arc", 4);
        UIManager.put("TextComponent.arc", 4);
        UIManager.put("Component.borderColor", new Color(0xB9C4BF));
        UIManager.put("Button.borderColor", new Color(0xB9C4BF));
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.margin", new Insets(5, 14, 5, 14));
        UIManager.put("TextField.margin", new Insets(6, 8, 6, 8));
        UIManager.put("PasswordField.margin", new Insets(6, 8, 6, 8));
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.cellMargins", new Insets(2, 8, 2, 8));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.selectionBackground", GREEN_SOFT);
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("Table.selectionInactiveBackground", GREEN_SOFT);
        UIManager.put("Table.selectionInactiveForeground", INK);
        UIManager.put("TableHeader.height", 34);
        UIManager.put("TableHeader.cellMargins", new Insets(2, 8, 2, 8));
        UIManager.put("TableHeader.separatorColor", Color.WHITE);
        UIManager.put("TableHeader.bottomSeparatorColor", MUTED);
        UIManager.put("TableHeader.foreground", MUTED);
    }

    private static Font load(String weight) {
        try (var file = Theme.class.getResourceAsStream("/fonts/SourceSans3-" + weight + ".ttf")) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, file);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Cannot load font " + weight, e);
        }
    }
}
