package com.namesorter.reader;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StandardInputNameReaderTest {

    @Test
    void shouldReadOneNamePerLine() throws IOException {

        assertEquals(
            List.of("Janet Parsons", "José García"),
            readAll(utf8("Janet Parsons\nJosé García\n"))
        );
    }

    @Test
    void shouldReadWindowsLineEndings() throws IOException {

        assertEquals(
            List.of("Janet Parsons", "Marin Alvarez"),
            readAll(utf8("Janet Parsons\r\nMarin Alvarez\r\n"))
        );
    }

    @Test
    void shouldIgnoreUtf8ByteOrderMark() throws IOException {

        assertEquals(
            List.of("Janet Parsons", "Marin Alvarez"),
            readAll(utf8("\uFEFFJanet Parsons\nMarin Alvarez\n"))
        );
    }

    @Test
    void shouldReadNothingFromEmptyInput() throws IOException {

        assertEquals(List.of(), readAll(utf8("")));
    }

    @Test
    void shouldExplainWhenTheInputIsNotUtf8() {

        // "Zoë" in Windows-1252: 0xEB is not a valid UTF-8 byte here. Without a reporting
        // decoder, it would quietly become U+FFFD and be sorted.
        InputStream windows1252 = new ByteArrayInputStream(
            new byte[] {'Z', 'o', (byte) 0xEB, ' ', 'S', 'm', 'i', 't', 'h', '\n'}
        );

        IOException e = assertThrows(
            IOException.class,
            () -> readAll(windows1252)
        );

        assertTrue(
            e.getMessage().contains("Standard input is not UTF-8 text"),
            e.getMessage()
        );
    }

    @Test
    void shouldNotCloseStandardInput() throws IOException {

        boolean[] closed = {false};

        InputStream in = new ByteArrayInputStream(utf8Bytes("Janet Parsons\n")) {
            @Override
            public void close() {
                closed[0] = true;
            }
        };

        readAll(in);

        assertFalse(closed[0], "standard input was closed");
    }

    private static List<String> readAll(InputStream in) throws IOException {

        List<String> lines = new ArrayList<>();

        try (LineSource source = new StandardInputNameReader(in).open()) {

            String line;

            while ((line = source.readLine()) != null) {
                lines.add(line);
            }
        }

        return lines;
    }

    private static InputStream utf8(String text) {
        return new ByteArrayInputStream(utf8Bytes(text));
    }

    private static byte[] utf8Bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
