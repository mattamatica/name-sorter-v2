package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameParserTest {

    private final NameParser parser = new NameParser();

    @Test
    void shouldParseEveryValidLine() {

        ParsedNames parsed = parser.parse(
                List.of("Janet Parsons", "Adonis Julius Archer"));

        assertEquals(
                List.of("Janet Parsons", "Adonis Julius Archer"),
                fullNames(parsed.getValidNames()));

        assertTrue(parsed.getInvalidNames().isEmpty());
    }

    @Test
    void shouldSkipBlankLinesButCountThem() {

        ParsedNames parsed = parser.parse(
                List.of("Janet Parsons", "", "   ", "Leo Gardner"));

        assertEquals(4, parsed.getLineCount());
        assertEquals(2, parsed.getValidNames().size());
        assertTrue(parsed.getInvalidNames().isEmpty());
    }

    @Test
    void shouldReportInvalidLinesWithLineNumbersAndContinue() {

        ParsedNames parsed = parser.parse(List.of(
                "Janet Parsons",
                "Cher",
                "Leo Gardner",
                "One Two Three Four Five"));

        assertEquals(2, parsed.getValidNames().size());

        List<InvalidName> invalid = parsed.getInvalidNames();

        assertEquals(2, invalid.size());

        assertEquals(2, invalid.get(0).getLineNumber());
        assertEquals("Cher", invalid.get(0).getName());

        assertEquals(4, invalid.get(1).getLineNumber());
    }

    @Test
    void shouldParseNothingFromNoLines() {

        ParsedNames parsed = parser.parse(List.of());

        assertEquals(0, parsed.getLineCount());
        assertTrue(parsed.getValidNames().isEmpty());
        assertTrue(parsed.getInvalidNames().isEmpty());
    }

    @Test
    void shouldTreatALineOfOnlyUnicodeSpacesAsBlank() {

        ParsedNames parsed = parser.parse(
                List.of("Janet Parsons", " 　", "Leo Gardner"));

        assertEquals(2, parsed.getValidNames().size());
        assertTrue(parsed.getInvalidNames().isEmpty());
    }

    private static List<String> fullNames(List<PersonName> names) {

        return names.stream()
                .map(PersonName::getFullName)
                .collect(Collectors.toList());
    }
}
