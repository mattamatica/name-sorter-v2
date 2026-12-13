
package com.namesorter.writer;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileNameWriterTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldWriteNamesToFile() throws IOException {

        Path file = tempDir.resolve("sorted.txt");

        List<PersonName> names = Arrays.asList(
                new PersonName("Olivia Bennett"),
                new PersonName("James Anderson"));

        FileNameWriter writer = new FileNameWriter(file.toString());

        writer.write(names);

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8);

        assertEquals(
                Arrays.asList(
                        "Olivia Bennett",
                        "James Anderson"),
                lines);
    }

    @Test
    void shouldCreateOutputFileIfMissing()
            throws IOException {

        Path file = tempDir.resolve("new-output.txt");

        FileNameWriter writer = new FileNameWriter(file.toString());

        writer.write(
                Arrays.asList(
                        new PersonName("James Anderson")));

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldOverwriteExistingFile()
            throws IOException {

        Path file = tempDir.resolve("existing.txt");

        Files.write(
                file,
                Arrays.asList(
                        "Old Name",
                        "Another Old Name"));

        FileNameWriter writer = new FileNameWriter(file.toString());

        writer.write(
                Arrays.asList(
                        new PersonName("James Anderson")));

        List<String> lines = Files.readAllLines(file);

        assertEquals(
                Arrays.asList("James Anderson"),
                lines);
    }

    @Test
    void shouldWriteUnicodeNames()
            throws IOException {

        Path file = tempDir.resolve("unicode.txt");

        List<PersonName> names = Arrays.asList(
                new PersonName("José García"),
                new PersonName("François Müller"),
                new PersonName("Søren Andersen"));

        FileNameWriter writer = new FileNameWriter(file.toString());

        writer.write(names);

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8);

        assertEquals(3, lines.size());
        assertEquals("José García", lines.get(0));
        assertEquals("François Müller", lines.get(1));
        assertEquals("Søren Andersen", lines.get(2));
    }
}
