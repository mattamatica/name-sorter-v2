package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NameOrderTest {

    private final NameOrder order = new NameOrder();

    @Test
    void shouldCompareByLastNameFirst() {

        assertSortsBefore("Olivia Anderson", "James Bennett");

        // The last name decides, even when the given names are in the other order.
        assertSortsBefore("Zoe Archer", "Adam Bentley");
    }

    @Test
    void shouldCompareByGivenNameWhenLastNamesMatch() {

        assertSortsBefore("Adam Smith", "James Smith");
    }

    @Test
    void shouldCompareTheNextGivenNameWhenEarlierOnesMatch() {

        assertSortsBefore("Adam James Carter", "Adam John Carter");
    }

    @Test
    void shouldPutFewerGivenNamesFirstWhenTheSharedOnesMatch() {

        assertSortsBefore("Adam Carter", "Adam James Carter");
    }

    @Test
    void shouldIgnoreCaseInTheWords() {

        // With case, "B" would sort before "a".
        assertSortsBefore("anna adams", "Bob Adams");
    }

    @Test
    void shouldBreakATieOfCaseOnlyWithCase() {

        assertSortsBefore("James Anderson", "james anderson");
    }

    @Test
    void shouldGiveTheSameResultForEitherInputOrderWhenNamesDifferOnlyInCase() {

        NameSorter sorter = new NameSorter(order);
        List<String> expected = List.of("James Anderson", "james anderson");

        for (List<String> input : List.of(expected, List.of("james anderson", "James Anderson"))) {

            List<String> sorted = sorter.sort(input.stream().map(PersonName::new).toList())
                    .stream()
                    .map(PersonName::getFullName)
                    .toList();

            assertEquals(expected, sorted, "input " + input);
        }
    }

    @Test
    void shouldKeepHyphens() {

        // Collator ignores the hyphen and would put "El-Sayed" after "Elliott".
        assertSortsBefore("Mina El-Sayed", "Athena Elliott");
    }

    @Test
    void shouldKeepApostrophes() {

        assertSortsBefore("Declan O'Connor", "Ava Oakley");
    }

    @Test
    void shouldSortAccentedLettersAsTheirPlainLetters() {

        // "García" sorts as "garcia", so it comes before "Garcias".
        // Without accent removal, "í" would sort after every plain letter.
        assertSortsBefore("Ana García", "Ana Garcias");
    }

    @Test
    void shouldCompareTheFullTextWhenNamesOtherwiseMatch() {

        // Only the accent differs, so the full text decides, and the result
        // does not depend on which name came first in the input.
        assertSortsBefore("Jose Garcia", "José García");
    }

    @Test
    void shouldBuildAKeyWithoutCaseOrAccents() {

        NameOrder.SortKey key = order.keyOf(new PersonName("José María García"));

        assertEquals("garcia", key.lastName());
        assertEquals(List.of("jose", "maria"), key.givenNames());
        assertEquals("José María García", key.fullName());
    }

    @Test
    void shouldSortByTheWholeLastNameBeforeAComma() {

        // Written with the comma after "Beethoven", the name sorts under B.
        assertSortsBefore("Johann Sebastian Bach", "Beethoven, Ludwig van");
        assertSortsBefore("Beethoven, Ludwig van", "Clara Schumann");

        // Written with "van" before the comma, it sorts under V.
        assertSortsBefore("Clara Schumann", "van Beethoven, Ludwig");
        assertSortsBefore("van Beethoven, Ludwig", "Anna Vaughn");
    }

    @Test
    void shouldSortTheTwoFormsOfOneNameTogether() {

        // Same last name and given names: only the full text differs.
        assertSortsBefore("Adam Smith", "John Smith");
        assertSortsBefore("John Smith", "Smith, John");
        assertSortsBefore("Smith, John", "Paul Smith");
    }

    @Test
    void shouldSortALastNameOfSeveralWordsWordByWord() {

        // The space between words sorts before any letter: "de vries" before "devries".
        assertSortsBefore("De Vries, Jan", "Jan Devries");
    }

    @Test
    void shouldBuildAKeyFromALastNameOfSeveralWords() {

        NameOrder.SortKey key = order.keyOf(new PersonName("de la Cruz, María"));

        assertEquals("de la cruz", key.lastName());
        assertEquals(List.of("maria"), key.givenNames());
    }

    private void assertSortsBefore(String earlier, String later) {

        PersonName first = new PersonName(earlier);

        PersonName second = new PersonName(later);

        assertTrue(
                order.compare(first, second) < 0,
                earlier + " should sort before " + later);

        assertTrue(
                order.compare(second, first) > 0,
                later + " should sort after " + earlier);
    }
}
