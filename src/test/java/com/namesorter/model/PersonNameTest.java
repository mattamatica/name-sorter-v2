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
    void shouldRejectNullName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PersonName(null));
    }

    @Test
    void shouldRejectEmptyName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PersonName(""));
    }

    @Test
    void shouldRejectWhitespaceOnlyName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PersonName("   "));
    }

    @Test
    void shouldRejectSingleWordName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PersonName("Anderson"));
    }

    @Test
    void shouldRejectMoreThanThreeGivenNames() {

        assertThrows(
                IllegalArgumentException.class,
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
                IllegalArgumentException.class,
                () -> new PersonName("\u00A0\u3000"));
    }
}
