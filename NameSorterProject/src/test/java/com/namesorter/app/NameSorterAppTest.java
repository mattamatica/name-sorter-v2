package com.namesorter.app;

import com.namesorter.model.PersonName;
import com.namesorter.reader.NameReader;
import com.namesorter.service.NameParser;
import com.namesorter.service.NameSorter;
import com.namesorter.writer.NameWriter;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameSorterAppTest {

    private final ByteArrayOutputStream messages = new ByteArrayOutputStream();

    private final List<String> written = new ArrayList<>();

    private final NameWriter recordingWriter = names -> written.addAll(
            names.stream()
                    .map(PersonName::getFullName)
                    .collect(Collectors.toList()));

    @Test
    void shouldWriteSortedNamesAndReturnSuccess() {

        int exitCode = app(() -> List.of("Leo Gardner", "Marin Alvarez")).run();

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
        assertTrue(messages().contains("Valid names: 2"), messages());
    }

    @Test
    void shouldReportInvalidLinesAndStillSortTheRest() {

        int exitCode = app(() -> List.of("Leo Gardner", "Cher", "Marin Alvarez")).run();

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
                () -> List.of("Leo Gardner"),
                new NameParser(),
                new NameSorter(),
                failingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.FILE_ERROR, app.run());
        assertTrue(messages().contains("Disk full"), messages());
    }

    private NameSorterApp app(NameReader reader) {

        return new NameSorterApp(
                reader,
                new NameParser(),
                new NameSorter(),
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));
    }

    private String messages() {
        return messages.toString(StandardCharsets.UTF_8);
    }
}
