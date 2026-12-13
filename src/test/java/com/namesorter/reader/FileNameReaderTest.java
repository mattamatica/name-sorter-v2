
package com.namesorter.reader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileNameReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldReadNamesFromFile() throws IOException {

        Path file = tempDir.resolve("names.txt");

        Files.write(
            file,
            List.of(
                "James Anderson",
                "Olivia Bennett",
                "William Carter"
            ),
            StandardCharsets.UTF_8
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        List<String> names = readAll(reader);

        assertEquals(3, names.size());

        assertEquals("James Anderson", names.get(0));
        assertEquals("Olivia Bennett", names.get(1));
        assertEquals("William Carter", names.get(2));
    }

    @Test
    void shouldReadUnicodeNames() throws IOException {

        Path file = tempDir.resolve("unicode.txt");

        Files.write(
            file,
            List.of(
                "José García",
                "François Müller",
                "Søren Andersen"
            ),
            StandardCharsets.UTF_8
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        List<String> names = readAll(reader);

        assertEquals("José García", names.get(0));
        assertEquals("François Müller", names.get(1));
        assertEquals("Søren Andersen", names.get(2));
    }

    @Test
    void shouldRejectMissingFile() {

        Path missingFile =
            tempDir.resolve("missing.txt");

        FileNameReader reader =
            new FileNameReader(missingFile.toString());

        assertThrows(
            FileNotFoundException.class,
            reader::open
        );
    }

    @Test
    void shouldRejectDirectoryAsInput() {

        FileNameReader reader =
            new FileNameReader(tempDir.toString());

        assertThrows(
            IOException.class,
            reader::open
        );
    }

    @Test
    void shouldPreserveEmptyLinesForValidation()
        throws IOException {

        Path file = tempDir.resolve("empty-lines.txt");

        Files.write(
            file,
            List.of(
                "James Anderson",
                "",
                "Olivia Bennett"
            ),
            StandardCharsets.UTF_8
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        List<String> names = readAll(reader);

        assertEquals(3, names.size());
        assertEquals("", names.get(1));
    }

    @Test
    void shouldIgnoreUtf8ByteOrderMark() throws IOException {

        // Some Windows editors start a UTF-8 file with a byte order mark (EF BB BF).
        Path file = tempDir.resolve("bom.txt");

        Files.write(
            file,
            "\uFEFFJanet Parsons\nMarin Alvarez\n".getBytes(StandardCharsets.UTF_8)
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        assertEquals(
            List.of("Janet Parsons", "Marin Alvarez"),
            readAll(reader)
        );
    }

    @Test
    void shouldExplainWhenTheFileIsNotUtf8() throws IOException {

        // "Zoë" in Windows-1252: 0xEB is not a valid UTF-8 byte here.
        Path file = tempDir.resolve("windows-1252.txt");

        Files.write(
            file,
            new byte[] {'Z', 'o', (byte) 0xEB, ' ', 'S', 'm', 'i', 't', 'h', '\n'}
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        IOException e = assertThrows(
            IOException.class,
            () -> readAll(reader)
        );

        assertTrue(
            e.getMessage().contains("is not UTF-8 text"),
            e.getMessage()
        );
    }

    @Test
    void shouldReadWindowsLineEndings() throws IOException {

        Path file = tempDir.resolve("crlf.txt");

        Files.write(
            file,
            "Janet Parsons\r\nMarin Alvarez\r\n".getBytes(StandardCharsets.UTF_8)
        );

        FileNameReader reader =
            new FileNameReader(file.toString());

        assertEquals(
            List.of("Janet Parsons", "Marin Alvarez"),
            readAll(reader)
        );
    }

    @Test
    void shouldGiveOneLineAtATimeAndThenNull() throws IOException {

        Path file = tempDir.resolve("names.txt");

        Files.write(file, List.of("Janet Parsons", "Marin Alvarez"));

        try (LineSource lines = new FileNameReader(file.toString()).open()) {

            assertEquals("Janet Parsons", lines.readLine());
            assertEquals("Marin Alvarez", lines.readLine());
            assertNull(lines.readLine());
        }
    }

    private static List<String> readAll(NameReader reader) throws IOException {

        List<String> lines = new ArrayList<>();

        try (LineSource source = reader.open()) {

            String line;

            while ((line = source.readLine()) != null) {
                lines.add(line);
            }
        }

        return lines;
    }
}
