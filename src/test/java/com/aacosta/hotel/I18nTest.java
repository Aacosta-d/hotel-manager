package com.aacosta.hotel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class I18nTest {

    /** Text passed to t(...), table columns, page titles and buttons, sections and validation messages. */
    private static final Pattern TEXT = Pattern.compile(
            "(?:\\bt\\(|Column<>\\(|\\.action\\(|section\\(|Page<>\\(|ValidationException\\()\"([^\"]+)\"|\"([A-Z][^\"]* [^\"]*\\.)\"");

    @Test
    void everyTextHasASpanishVersion() throws IOException {
        TreeSet<String> missing = new TreeSet<>();
        try (var files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher matcher = TEXT.matcher(Files.readString(file));
                while (matcher.find()) {
                    String text = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
                    if (!I18n.hasSpanish(text)) {
                        missing.add(text);
                    }
                }
            }
        }
        assertEquals(new TreeSet<>(), missing);
    }
}
