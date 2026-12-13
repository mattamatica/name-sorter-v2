package com.namesorter.model;

import org.junit.jupiter.api.Test;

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
}
