package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.model.PersonName;
import com.namesorter.reader.LineSource;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameParserTest {

    private final NameParser parser = new NameParser();

    private final List<InvalidName> invalid = new ArrayList<>();

    @Test
    void shouldParseEveryValidLine() throws IOException {

        ParsedNames parsed = parse("Janet Parsons", "Adonis Julius Archer");

        assertEquals(
                List.of("Janet Parsons", "Adonis Julius Archer"),
                fullNames(parsed));

        assertEquals(2, parsed.getValidCount());
        assertTrue(invalid.isEmpty());
    }

    @Test
    void shouldSkipBlankLinesButCountThem() throws IOException {

        ParsedNames parsed = parse("Janet Parsons", "", "   ", "Leo Gardner");

        assertEquals(List.of("Janet Parsons", "Leo Gardner"), fullNames(parsed));

        assertEquals(4, parsed.getLineCount());
        assertEquals(2, parsed.getValidCount());
        assertEquals(0, parsed.getInvalidCount());
    }

    @Test
    void shouldReportInvalidLinesWithLineNumbersAndContinue() throws IOException {

        ParsedNames parsed = parse(
                "Janet Parsons",
                "Cher",
                "Leo Gardner",
                "One Two Three Four Five");

        assertEquals(List.of("Janet Parsons", "Leo Gardner"), fullNames(parsed));

        assertEquals(2, parsed.getInvalidCount());
        assertEquals(2, invalid.size());

        assertEquals(2, invalid.get(0).getLineNumber());
        assertEquals("Cher", invalid.get(0).getName());

        assertEquals(4, invalid.get(1).getLineNumber());
    }

    @Test
    void shouldParseNamesWithACommaAndReportTheReasonForABadOne() throws IOException {

        ParsedNames parsed = parse(
                "Beethoven, Ludwig van",
                "Smith, John, Paul",
                "Janet Parsons");

        assertEquals(List.of("Beethoven, Ludwig van", "Janet Parsons"), fullNames(parsed));

        assertEquals(1, invalid.size());
        assertEquals(2, invalid.get(0).getLineNumber());
        assertEquals("Expected at most one comma", invalid.get(0).getReason());
    }

    @Test
    void shouldReportAnInvalidLineAsSoonAsItIsRead() throws IOException {

        ParsedNames parsed = parse("Cher", "Janet Parsons", "Madonna");

        assertEquals("Janet Parsons", parsed.next().getFullName());

        // "Madonna" has not been read yet.
        assertEquals(1, invalid.size());
        assertEquals("Cher", invalid.get(0).getName());
    }

    @Test
    void shouldParseNothingFromNoLines() throws IOException {

        ParsedNames parsed = parse();

        assertNull(parsed.next());
        assertEquals(0, parsed.getLineCount());
        assertEquals(0, parsed.getValidCount());
        assertTrue(invalid.isEmpty());
    }

    @Test
    void shouldTreatALineOfOnlyUnicodeSpacesAsBlank() throws IOException {

        ParsedNames parsed = parse("Janet Parsons", "\u00A0\u3000", "Leo Gardner");

        assertEquals(2, fullNames(parsed).size());
        assertTrue(invalid.isEmpty());
    }

    private ParsedNames parse(String... lines) {
        return parser.parse(LineSource.of(List.of(lines)), invalid::add);
    }

    private static List<String> fullNames(ParsedNames parsed) throws IOException {

        List<String> names = new ArrayList<>();

        PersonName name;

        while ((name = parsed.next()) != null) {
            names.add(name.getFullName());
        }

        return names;
    }
}
