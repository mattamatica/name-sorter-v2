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
    void shouldCompareNamesBySurname() {

        PersonName first = new PersonName("James Anderson");

        PersonName second = new PersonName("Olivia Bennett");

        assertTrue(first.compareTo(second) < 0);
    }

    @Test
    void shouldCompareNamesByGivenNameWhenSurnamesMatch() {

        PersonName first = new PersonName("Adam Smith");

        PersonName second = new PersonName("James Smith");

        assertTrue(first.compareTo(second) < 0);
    }

    @Test
    void shouldHandleCaseInsensitiveComparison() {

        PersonName first = new PersonName("James Anderson");

        PersonName second = new PersonName("james anderson");

        assertEquals(
                0,
                first.compareTo(second));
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
}
