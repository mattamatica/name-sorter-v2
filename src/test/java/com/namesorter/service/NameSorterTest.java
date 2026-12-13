
package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class NameSorterTest {

    private NameSorter sorter;

    @BeforeEach
    void setUp() {
        sorter = new NameSorter();
    }

    @Test
    void shouldSortNamesBySurname() {

        List<PersonName> names = Arrays.asList(
                new PersonName("James Wilson"),
                new PersonName("Olivia Anderson"),
                new PersonName("Lucas Brown"),
                new PersonName("Sophia Carter"));

        List<PersonName> sorted = sorter.sort(names);

        assertEquals(
                Arrays.asList(
                        "Olivia Anderson",
                        "Lucas Brown",
                        "Sophia Carter",
                        "James Wilson"),
                getNames(sorted));
    }

    @Test
    void shouldSortNamesByGivenNameWhenSurnamesMatch() {

        List<PersonName> names = Arrays.asList(
                new PersonName("William Smith"),
                new PersonName("Adam Smith"),
                new PersonName("James Smith"));

        List<PersonName> sorted = sorter.sort(names);

        assertEquals(
                Arrays.asList(
                        "Adam Smith",
                        "James Smith",
                        "William Smith"),
                getNames(sorted));
    }

    @Test
    void shouldHandleMultipleGivenNames() {

        List<PersonName> names = Arrays.asList(
                new PersonName("William James Carter"),
                new PersonName("Adam Carter"),
                new PersonName("James Carter"));

        List<PersonName> sorted = sorter.sort(names);

        assertEquals(
                Arrays.asList(
                        "Adam Carter",
                        "James Carter",
                        "William James Carter"),
                getNames(sorted));
    }

    @Test
    void shouldHandleDuplicateNames() {

        List<PersonName> names = Arrays.asList(
                new PersonName("James Anderson"),
                new PersonName("James Anderson"),
                new PersonName("Olivia Bennett"));

        List<PersonName> sorted = sorter.sort(names);

        assertEquals(3, sorted.size());

        assertEquals(
                2,
                Collections.frequency(
                        getNames(sorted),
                        "James Anderson"));
    }

    @Test
    void shouldHandleEmptyList() {

        List<PersonName> sorted = sorter.sort(Collections.emptyList());

        assertTrue(sorted.isEmpty());
    }

    @Test
    void shouldNotModifyOriginalList() {

        List<PersonName> original = Arrays.asList(
                new PersonName("James Wilson"),
                new PersonName("Adam Anderson"));

        List<PersonName> sorted = sorter.sort(original);

        assertEquals(
                "James Wilson",
                original.get(0).getFullName());

        assertEquals(
                "Adam Anderson",
                sorted.get(0).getFullName());
    }

    @Test
    void shouldReturnSortedUnicodeNames() {

        List<PersonName> names = Arrays.asList(
                new PersonName("José García"),
                new PersonName("Anna Anderson"),
                new PersonName("Søren Brown"));

        List<PersonName> sorted = sorter.sort(names);

        assertEquals(
                3,
                sorted.size());

        assertTrue(
                isSorted(sorted));
    }

    @Test
    void shouldSortInTheOrderItIsGiven() {

        NameSorter reverseSorter = new NameSorter(new NameOrder().reversed());

        List<PersonName> names = Arrays.asList(
                new PersonName("Olivia Anderson"),
                new PersonName("James Wilson"));

        assertEquals(
                Arrays.asList("James Wilson", "Olivia Anderson"),
                getNames(reverseSorter.sort(names)));
    }

    @Test
    void shouldBuildEachKeyOnlyOnce() {

        List<PersonName> keysBuilt = new ArrayList<>();

        KeyedOrder<String> byLastName = name -> {
            keysBuilt.add(name);
            return name.getLastName();
        };

        List<PersonName> names = Arrays.asList(
                new PersonName("James Wilson"),
                new PersonName("Olivia Anderson"),
                new PersonName("Leo Gardner"),
                new PersonName("Marin Alvarez"));

        List<PersonName> sorted = new NameSorter(byLastName).sort(names);

        assertEquals(
                Arrays.asList("Marin Alvarez", "Olivia Anderson", "Leo Gardner", "James Wilson"),
                getNames(sorted));

        // A sort of 4 names makes at least 3 comparisons. Without prebuilt keys, that would be
        // at least 6 keys.
        assertEquals(names.size(), keysBuilt.size());
        assertTrue(keysBuilt.containsAll(names));
    }

    private List<String> getNames(List<PersonName> people) {

        return people.stream()
                .map(PersonName::getFullName)
                .collect(Collectors.toList());
    }

    private boolean isSorted(List<PersonName> people) {

        for (int i = 1; i < people.size(); i++) {

            if (new NameOrder().compare(
                    people.get(i - 1),
                    people.get(i)) > 0) {
                return false;
            }
        }

        return true;
    }
}
