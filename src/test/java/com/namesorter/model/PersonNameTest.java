package com.namesorter.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersonNameTest {

    @Test
    void shouldAcceptSingleGivenName() {

        PersonName person = new PersonName("James Anderson");

        assertEquals("James Anderson", person.getFullName());
        assertEquals("Anderson", person.getLastName());
        assertEquals(1, person.getGivenNames().size());
    }

    @Test
    void shouldAcceptMultipleGivenNames() {

        PersonName person = new PersonName("William James Carter");

        assertEquals("Carter", person.getLastName());

        assertEquals(
                2,
                person.getGivenNames().size());
    }

    @Test
    void shouldAcceptThreeGivenNames() {

        PersonName person = new PersonName("John Michael David Smith");

        assertEquals("Smith", person.getLastName());

        assertEquals(
                3,
                person.getGivenNames().size());
    }

    @Test
    void shouldTreatNullAsAProgrammingErrorNotAnInvalidName() {

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new PersonName(null));

        // The parser reports only InvalidNameException as an invalid line.
        assertFalse(e instanceof InvalidNameException);
    }

    @Test
    void shouldRejectEmptyName() {
        assertRejected("", "Name cannot be empty");
    }

    @Test
    void shouldRejectWhitespaceOnlyName() {

        assertThrows(
                InvalidNameException.class,
                () -> new PersonName("   "));
    }

    @Test
    void shouldRejectSingleWordName() {

        assertThrows(
                InvalidNameException.class,
                () -> new PersonName("Anderson"));
    }

    @Test
    void shouldRejectMoreThanThreeGivenNames() {

        assertThrows(
                InvalidNameException.class,
                () -> new PersonName(
                        "John Michael David James Smith"));
    }

    @Test
    void shouldTrimSurroundingWhitespace() {

        PersonName person = new PersonName("  James Anderson  ");

        assertEquals(
                "James Anderson",
                person.getFullName());
    }

    @Test
    void shouldSupportAccentedCharacters() {

        PersonName person = new PersonName("José García");

        assertEquals("García", person.getLastName());
        assertEquals("José", person.getGivenNames().get(0));
    }

    @Test
    void shouldSupportHyphenatedNames() {

        PersonName person = new PersonName("Anne-Marie Smith");

        assertEquals("Anne-Marie", person.getGivenNames().get(0));
    }

    @Test
    void shouldSupportApostrophes() {

        PersonName person = new PersonName("Patrick O'Connor");

        assertEquals("O'Connor", person.getLastName());
    }

    @Test
    void shouldBeEqualToANameWithTheSameText() {

        PersonName first = new PersonName("James Anderson");

        PersonName second = new PersonName("  James Anderson ");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldNotBeEqualToADifferentName() {

        assertNotEquals(
                new PersonName("James Anderson"),
                new PersonName("James Andersen"));
    }

    @Test
    void shouldNotAllowGivenNamesToBeChanged() {

        PersonName person = new PersonName("Adonis Julius Archer");

        assertThrows(
                UnsupportedOperationException.class,
                () -> person.getGivenNames().set(0, "Changed"));
    }

    @Test
    void shouldSplitOnANoBreakSpace() {

        PersonName person = new PersonName("Anna\u00A0Marie Smith");

        assertEquals("Smith", person.getLastName());
        assertEquals(List.of("Anna", "Marie"), person.getGivenNames());
    }

    @Test
    void shouldSplitOnOtherUnicodeSpaces() {

        // Em space, narrow no-break space, ideographic space
        PersonName person = new PersonName("Anna\u2003Marie\u202FJo\u3000Smith");

        assertEquals("Smith", person.getLastName());
        assertEquals(List.of("Anna", "Marie", "Jo"), person.getGivenNames());
    }

    @Test
    void shouldRemoveUnicodeSpacesAtTheEnds() {

        PersonName person = new PersonName("\u00A0Anna Smith\u00A0\u3000");

        assertEquals("Anna Smith", person.getFullName());
        assertEquals("Smith", person.getLastName());
    }

    @Test
    void shouldRejectANameOfOnlyUnicodeSpaces() {

        assertThrows(
                InvalidNameException.class,
                () -> new PersonName("\u00A0\u3000"));
    }

    @Test
    void shouldReadTheLastNameBeforeAComma() {

        PersonName person = new PersonName("Beethoven, Ludwig van");

        assertEquals("Beethoven", person.getLastName());
        assertEquals(List.of("Ludwig", "van"), person.getGivenNames());
    }

    @Test
    void shouldAcceptALastNameOfSeveralWordsBeforeAComma() {

        PersonName person = new PersonName("de la Cruz, Maria Elena");

        assertEquals("de la Cruz", person.getLastName());
        assertEquals(List.of("Maria", "Elena"), person.getGivenNames());
    }

    @Test
    void shouldKeepTheFullNameAsWrittenWithAComma() {

        // Run files and the output keep the comma, so the name is read the same way again.
        PersonName person = new PersonName("  van Beethoven ,Ludwig  ");

        assertEquals("van Beethoven ,Ludwig", person.getFullName());
        assertEquals("van Beethoven", person.getLastName());
        assertEquals(List.of("Ludwig"), person.getGivenNames());
    }

    @Test
    void shouldPutOneSpaceBetweenTheWordsOfALastName() {

        PersonName person = new PersonName("van\u00A0\u00A0Beethoven, Ludwig");

        assertEquals("van Beethoven", person.getLastName());
    }

    @Test
    void shouldAcceptThreeGivenNamesAfterAComma() {

        PersonName person = new PersonName("Clarke, Hunter Uriah Mathew");

        assertEquals(List.of("Hunter", "Uriah", "Mathew"), person.getGivenNames());
    }

    @Test
    void shouldRejectMoreThanOneComma() {
        assertRejected("Smith, John, Paul", "Expected at most one comma");
    }

    @Test
    void shouldRejectACommaWithNoLastName() {
        assertRejected(", John", "Expected a surname before the comma");
    }

    @Test
    void shouldRejectACommaWithNoGivenNames() {
        assertRejected("Smith ,  ", "Expected 1-3 given names after the comma");
    }

    @Test
    void shouldRejectMoreThanThreeGivenNamesAfterAComma() {
        assertRejected("Clarke, Hunter Uriah Mathew Paul", "Expected 1-3 given names after the comma");
    }

    @Test
    void shouldRejectOnlyAComma() {
        assertRejected(",", "Expected a surname before the comma");
    }

    private static void assertRejected(String text, String reason) {

        InvalidNameException e = assertThrows(
                InvalidNameException.class,
                () -> new PersonName(text));

        assertEquals(reason, e.getMessage());
    }
}
