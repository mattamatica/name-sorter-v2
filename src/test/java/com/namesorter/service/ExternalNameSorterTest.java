package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ExternalNameSorterTest {

    @TempDir
    Path temporary;

    @Test
    void shouldSortInMemoryWhenTheNamesFitInOneChunk() throws IOException {

        ExternalNameSorter sorter = sorter(10, 2);

        try (SortedNames sorted = sorter.sort(source("Leo Gardner", "Marin Alvarez"))) {

            assertEquals(List.of("Marin Alvarez", "Leo Gardner"), fullNames(sorted));

            assertEquals(0, filesIn(temporary), "no temporary files should be made");
        }
    }

    @Test
    void shouldGiveTheSameOrderAsAnInMemorySort() throws IOException {

        List<PersonName> names = longSampleList();

        List<String> inMemory = fullNames(new NameSorter().sort(names));

        // 1,164 names in chunks of 10 make 117 runs. With at most 3 runs per merge, the runs
        // are merged in several passes before the result is read.
        try (SortedNames sorted = sorter(10, 3).sort(source(names))) {

            assertEquals(inMemory, fullNames(sorted));
        }
    }

    @Test
    void shouldGiveTheSameOrderAsAnInMemorySortWithALocale() throws IOException {

        LocaleNameOrder swedish = new LocaleNameOrder(Locale.forLanguageTag("sv"));

        List<PersonName> names = new ArrayList<>(longSampleList());
        names.add(new PersonName("Sven Åberg"));
        names.add(new PersonName("Eva Östlund"));

        List<String> inMemory = fullNames(new NameSorter(swedish).sort(names));

        try (SortedNames sorted = new ExternalNameSorter(swedish, 10, 3, temporary)
                .sort(source(names))) {

            assertEquals(inMemory, fullNames(sorted));
        }

        // Å and Ö come after Z in Swedish, so these two names are last.
        assertEquals(List.of("Sven Åberg", "Eva Östlund"), inMemory.subList(inMemory.size() - 2, inMemory.size()));
    }

    @Test
    void shouldKeepEqualNamesInInputOrderAcrossRuns() throws IOException {

        // These names are equal in the order: only their case differs. With one name per
        // run, they can only stay in input order if the merge is stable.
        List<String> input = List.of("anna smith", "Anna Smith", "ANNA SMITH", "Adam Smith");

        try (SortedNames sorted = sorter(1, 2).sort(source(input))) {

            assertEquals(
                    List.of("Adam Smith", "anna smith", "Anna Smith", "ANNA SMITH"),
                    fullNames(sorted));
        }
    }

    @Test
    void shouldReadNamesWithACommaBackFromTheRunFiles() throws IOException {

        // Each name is written to a run file and parsed again. If the comma were lost,
        // "van Beethoven" would come back with "Beethoven" as its last name and sort under B.
        List<String> input = List.of(
                "van Beethoven, Ludwig", "Clara Schumann", "Johann Sebastian Bach", "Anna Vaughn");

        List<String> inMemory = fullNames(new NameSorter().sort(
                input.stream().map(PersonName::new).toList()));

        try (SortedNames sorted = sorter(1, 2).sort(source(input))) {

            assertEquals(inMemory, fullNames(sorted));
            assertEquals(
                    List.of("Johann Sebastian Bach", "Clara Schumann", "van Beethoven, Ludwig", "Anna Vaughn"),
                    fullNames(sorted));
        }
    }

    @Test
    void shouldSortAnInputOfExactlyOneChunk() throws IOException {

        try (SortedNames sorted = sorter(2, 2).sort(source("Leo Gardner", "Marin Alvarez"))) {

            assertEquals(List.of("Marin Alvarez", "Leo Gardner"), fullNames(sorted));
        }
    }

    @Test
    void shouldSortNoNames() throws IOException {

        try (SortedNames sorted = sorter(2, 2).sort(source())) {

            assertEquals(List.of(), fullNames(sorted));
        }
    }

    @Test
    void shouldGiveTheSameNamesEachTimeTheResultIsRead() throws IOException {

        // SortedNames promises that the result can be read more than once.
        try (SortedNames sorted = sorter(2, 2).sort(
                source("Leo Gardner", "Marin Alvarez", "Janet Parsons", "Vaughn Lewis"))) {

            assertEquals(fullNames(sorted), fullNames(sorted));
        }
    }

    @Test
    void shouldDeleteTheTemporaryFilesWhenClosed() throws IOException {

        SortedNames sorted = sorter(2, 2).sort(
                source("Leo Gardner", "Marin Alvarez", "Janet Parsons", "Vaughn Lewis",
                        "Adonis Julius Archer"));

        assertTrue(filesIn(temporary) > 0);

        sorted.close();

        assertEquals(0, filesIn(temporary));
    }

    @Test
    void shouldDeleteTheTemporaryFilesWhenClosedPartwayThroughReading() throws IOException {

        SortedNames sorted = sorter(1, 4).sort(
                source("Leo Gardner", "Marin Alvarez", "Janet Parsons"));

        // Stop after one name, as a writer that fails would, so the run files are still open.
        Iterator<PersonName> names = sorted.iterator();
        names.next();

        sorted.close();

        assertEquals(0, filesIn(temporary));
    }

    @Test
    void shouldDeleteTheTemporaryFilesWhenTheInputFails() throws IOException {

        List<PersonName> names = List.of(
                new PersonName("Leo Gardner"),
                new PersonName("Marin Alvarez"),
                new PersonName("Janet Parsons"));

        Iterator<PersonName> remaining = names.iterator();

        // Fails after 3 names, when 1 run has been written.
        NameSource failing = () -> {
            if (remaining.hasNext()) {
                return remaining.next();
            }
            throw new IOException("Disk read error");
        };

        IOException thrown = assertThrows(
                IOException.class,
                () -> sorter(2, 2).sort(failing));

        assertEquals("Disk read error", thrown.getMessage());

        assertEquals(0, filesIn(temporary));
    }

    @Test
    void shouldRejectAChunkSizeBelowOne() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sorter(0, 2));
    }

    @Test
    void shouldRejectFewerThanTwoRunsPerMerge() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sorter(10, 1));
    }

    private ExternalNameSorter sorter(int chunkSize, int maxRunsPerMerge) {
        return new ExternalNameSorter(new NameOrder(), chunkSize, maxRunsPerMerge, temporary);
    }

    private static NameSource source(String... names) {
        return source(List.of(names));
    }

    private static NameSource source(List<?> names) {

        Iterator<?> remaining = names.iterator();

        return () -> {

            if (!remaining.hasNext()) {
                return null;
            }

            Object next = remaining.next();

            return next instanceof PersonName person ? person : new PersonName((String) next);
        };
    }

    private static List<String> fullNames(Iterable<PersonName> names) {

        List<String> fullNames = new ArrayList<>();

        for (PersonName name : names) {
            fullNames.add(name.getFullName());
        }

        return fullNames;
    }

    /** Counts the files left in the directory, in any subdirectory too. */
    private static long filesIn(Path directory) throws IOException {

        try (Stream<Path> files = Files.walk(directory)) {
            return files.filter(file -> !file.equals(directory)).count();
        }
    }

    private static List<PersonName> longSampleList() throws IOException {

        try (InputStream in = ExternalNameSorterTest.class
                .getResourceAsStream("/unsorted-names-list-long.txt")) {

            assertNotNull(in, "Missing test resource: unsorted-names-list-long.txt");

            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .filter(line -> !line.isBlank())
                    .map(PersonName::new)
                    .collect(Collectors.toList());
        }
    }
}
