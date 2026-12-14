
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
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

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

    @Test
    void shouldKeepTheOldFileIfTheWriteFailsPartway()
            throws IOException {

        Path file = tempDir.resolve("sorted.txt");

        Files.write(file, List.of("Old Name"));

        // The null fails after the first name has been written.
        List<PersonName> names = Arrays.asList(
                new PersonName("James Anderson"),
                null);

        FileNameWriter writer = new FileNameWriter(file.toString());

        assertThrows(
                NullPointerException.class,
                () -> writer.write(names));

        assertEquals(List.of("Old Name"), Files.readAllLines(file));
    }

    @Test
    void shouldKeepTheExistingFileWhenClosedWithoutACommit()
            throws IOException {

        Path file = tempDir.resolve("sorted.txt");
        Files.write(file, List.of("Old Name"));

        try (NameWriter.Output output = new FileNameWriter(file.toString()).open()) {
            output.write(new PersonName("James Anderson"));
        }

        assertEquals(List.of("Old Name"), Files.readAllLines(file));
        assertEquals(List.of(file), filesIn(tempDir));
    }

    @Test
    void shouldLeaveNoTemporaryFileAfterAFailedWrite()
            throws IOException {

        Path file = tempDir.resolve("sorted.txt");

        FileNameWriter writer = new FileNameWriter(file.toString());

        assertThrows(
                NullPointerException.class,
                () -> writer.write(Arrays.asList((PersonName) null)));

        assertEquals(List.of(), filesIn(tempDir));
    }

    @Test
    void shouldLeaveNoTemporaryFileAfterASuccessfulWrite()
            throws IOException {

        Path file = tempDir.resolve("sorted.txt");

        new FileNameWriter(file.toString())
                .write(List.of(new PersonName("James Anderson")));

        assertEquals(List.of(file), filesIn(tempDir));
    }

    @Test
    void shouldRefuseToReplaceADirectory()
            throws IOException {

        Path directory = Files.createDirectory(tempDir.resolve("sorted.txt"));

        FileNameWriter writer = new FileNameWriter(directory.toString());

        assertThrows(
                IOException.class,
                () -> writer.write(List.of(new PersonName("James Anderson"))));

        assertTrue(Files.isDirectory(directory));
    }

    @Test
    void shouldWriteThroughASymbolicLink()
            throws IOException {

        Path realFile = tempDir.resolve("real.txt");
        Path link = tempDir.resolve("link.txt");

        Files.write(realFile, List.of("Old Name"));

        try {
            Files.createSymbolicLink(link, realFile);
        } catch (IOException | UnsupportedOperationException e) {
            // Windows allows symbolic links only with Developer Mode or administrator rights.
            assumeTrue(false, "Cannot create symbolic links here: " + e);
        }

        new FileNameWriter(link.toString())
                .write(List.of(new PersonName("James Anderson")));

        assertTrue(Files.isSymbolicLink(link));
        assertEquals(List.of("James Anderson"), Files.readAllLines(realFile));
    }

    private static List<Path> filesIn(Path directory) throws IOException {

        try (Stream<Path> files = Files.list(directory)) {
            return files.toList();
        }
    }
}
