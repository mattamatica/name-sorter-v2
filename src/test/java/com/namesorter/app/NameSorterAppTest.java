package com.namesorter.app;

import com.namesorter.model.PersonName;
import com.namesorter.reader.FileNameReader;
import com.namesorter.reader.LineSource;
import com.namesorter.reader.NameReader;
import com.namesorter.reader.StandardInputNameReader;
import com.namesorter.service.NameParser;
import com.namesorter.service.ExternalNameSorter;
import com.namesorter.service.NameOrder;
import com.namesorter.writer.NameWriter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameSorterAppTest {

    private final ByteArrayOutputStream messages = new ByteArrayOutputStream();

    private final List<String> written = new ArrayList<>();

    private final NameWriter recordingWriter = names -> {
        for (PersonName name : names) {
            written.add(name.getFullName());
        }
    };

    @Test
    void shouldWriteSortedNamesAndReturnSuccess() {

        int exitCode = app(lines("Leo Gardner", "Marin Alvarez")).run();

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
        assertTrue(messages().contains("Valid names: 2"), messages());
    }

    @Test
    void shouldReportInvalidLinesAndStillSortTheRest() {

        int exitCode = app(lines("Leo Gardner", "Cher", "Marin Alvarez")).run();

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
        assertTrue(messages().contains("Line 2: Cher"), messages());
    }

    @Test
    void shouldReturnFileErrorWhenTheInputCannotBeRead() {

        NameReader failingReader = () -> {
            throw new IOException("File not found: names.txt");
        };

        int exitCode = app(failingReader).run();

        assertEquals(NameSorterApp.FILE_ERROR, exitCode);
        assertTrue(written.isEmpty());
        assertTrue(messages().contains("File not found: names.txt"), messages());
    }

    @Test
    void shouldReturnFileErrorWhenTheOutputCannotBeWritten() {

        NameWriter failingWriter = names -> {
            throw new IOException("Disk full");
        };

        NameSorterApp app = new NameSorterApp(
                lines("Leo Gardner"),
                new NameParser(),
                new ExternalNameSorter(),
                failingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.FILE_ERROR, app.run());
        assertTrue(messages().contains("Disk full"), messages());
    }

    @Test
    void shouldSortAListLargerThanOneChunkUsingTemporaryFiles(@TempDir Path temporary)
            throws IOException {

        // Chunks of 2 names, so 5 names make 3 runs, and at most 2 runs are merged at once.
        ExternalNameSorter smallChunks = new ExternalNameSorter(new NameOrder(), 2, 2, temporary);

        NameSorterApp app = new NameSorterApp(
                lines("Leo Gardner", "Cher", "Marin Alvarez", "Janet Parsons",
                        "Adonis Julius Archer", "Vaughn Lewis"),
                new NameParser(),
                smallChunks,
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, app.run());

        assertEquals(
                List.of("Marin Alvarez", "Adonis Julius Archer", "Leo Gardner", "Vaughn Lewis",
                        "Janet Parsons"),
                written);

        assertTrue(messages().contains("Line 2: Cher"), messages());
        assertTrue(messages().contains("Valid names: 5"), messages());

        try (Stream<Path> left = Files.list(temporary)) {
            assertEquals(0, left.count(), "temporary files were not deleted");
        }
    }

    @Test
    void shouldReadStandardInputForADash() {

        assertTrue(NameSorterApp.readerFor("-") instanceof StandardInputNameReader);
        assertTrue(NameSorterApp.readerFor("names.txt") instanceof FileNameReader);
    }

    @Test
    void shouldSortNamesFromStandardInput() {

        NameReader standardInput = new StandardInputNameReader(new ByteArrayInputStream(
                "Leo Gardner\nMarin Alvarez\n".getBytes(StandardCharsets.UTF_8)));

        assertEquals(NameSorterApp.SUCCESS, app(standardInput).run());
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
    }

    @Test
    void shouldRefuseToOverwriteTheInputFile() {

        assertTrue(NameSorterApp.isSameFile("names.txt", "./names.txt"));
        assertFalse(NameSorterApp.isSameFile("names.txt", "sorted-names-list.txt"));
    }

    @Test
    void shouldAllowAnyOutputFileForStandardInput() {

        // A file named "-" is not the input when the input is standard input.
        assertFalse(NameSorterApp.isSameFile("-", "-"));
    }

    private static NameReader lines(String... lines) {
        return () -> LineSource.of(List.of(lines));
    }

    private NameSorterApp app(NameReader reader) {

        return new NameSorterApp(
                reader,
                new NameParser(),
                new ExternalNameSorter(),
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));
    }

    private String messages() {
        return messages.toString(StandardCharsets.UTF_8);
    }
}
