package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Sorts the sample lists in ../common and compares the result, line by line, with the expected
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

        List<PersonName> names = readLines(input).stream()
                .filter(line -> !line.isBlank())
                .map(PersonName::new)
                .collect(Collectors.toList());

        List<String> sorted = sorter.sort(names).stream()
                .map(PersonName::getFullName)
                .collect(Collectors.toList());

        assertEquals(readLines(expected), sorted);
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
