package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Sorts the sample lists in common/ and compares the result, line by line, with the expected
 * lists there. These are the lists the program is assessed against.
 */
class SampleListsTest {

    private final NameSorter sorter = new NameSorter();

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "unsorted-names-list.txt,      expected-names-list.txt",
            "unsorted-names-list-long.txt, expected-names-list-long.txt",
    })
    void sortsTheSampleListIntoTheExpectedOrder(String input, String expected)
            throws IOException {

        assertEquals(readLines(expected), sortedLines(sorter, input));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "unsorted-names-list.txt,      expected-names-list.txt",
            "unsorted-names-list-long.txt, expected-names-list-long.txt",
    })
    void sortsTheSampleListTheSameWayWithoutPrebuiltKeys(String input, String expected)
            throws IOException {

        // A method reference is a plain Comparator, so NameSorter builds no keys first.
        NameSorter comparatorOnly = new NameSorter(new NameOrder()::compare);

        assertEquals(readLines(expected), sortedLines(comparatorOnly, input));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"en", "de", "fr", "es"})
    void sortsTheLongSampleListIntoTheExpectedOrderWithALocale(String languageTag)
            throws IOException {

        // The sample names use plain Latin letters, so these languages agree with the default
        // order, hyphens and apostrophes included.
        NameSorter withLocale = new NameSorter(new LocaleNameOrder(Locale.forLanguageTag(languageTag)));

        assertEquals(
                readLines("expected-names-list-long.txt"),
                sortedLines(withLocale, "unsorted-names-list-long.txt"));
    }

    private static List<String> sortedLines(NameSorter sorter, String input)
            throws IOException {

        List<PersonName> names = readLines(input).stream()
                .filter(line -> !line.isBlank())
                .map(PersonName::new)
                .collect(Collectors.toList());

        return sorter.sort(names).stream()
                .map(PersonName::getFullName)
                .collect(Collectors.toList());
    }

    private static List<String> readLines(String resource) throws IOException {

        try (InputStream in = SampleListsTest.class.getResourceAsStream("/" + resource)) {

            if (in == null) {
                throw new IOException("Missing test resource: " + resource);
            }

            return new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .collect(Collectors.toList());
        }
    }
}
