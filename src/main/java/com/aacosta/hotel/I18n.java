package com.aacosta.hotel;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** English text is the key; es.txt holds the Spanish version, one "English = Spanish" pair per line. */
public final class I18n {

    private static final Map<String, String> SPANISH = load();
    private static boolean spanish;

    private I18n() { }

    public static void useSpanish(boolean value) {
        spanish = value;
        Locale.setDefault(locale());
    }

    public static boolean isSpanish() {
        return spanish;
    }

    public static Locale locale() {
        return spanish ? Locale.of("es", "MX") : Locale.US;
    }

    public static String t(String english, Object... args) {
        String text = spanish ? SPANISH.getOrDefault(english, english) : english;
        return args.length == 0 ? text : String.format(locale(), text, args);
    }

    public static boolean hasSpanish(String english) {
        return SPANISH.containsKey(english);
    }

    private static Map<String, String> load() {
        Map<String, String> map = new HashMap<>();
        try (var reader = new BufferedReader(new InputStreamReader(
                I18n.class.getResourceAsStream("/es.txt"), StandardCharsets.UTF_8))) {
            reader.lines().map(line -> line.split(" = ", 2)).filter(p -> p.length == 2).forEach(p -> map.put(p[0], p[1]));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return map;
    }
}
