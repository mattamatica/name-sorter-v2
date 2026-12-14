package com.namesorter.service;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class LocaleNameOrderTest {

    private static final LocaleNameOrder ENGLISH = new LocaleNameOrder(Locale.ENGLISH);
    private static final LocaleNameOrder SWEDISH = new LocaleNameOrder(Locale.forLanguageTag("sv"));
    private static final LocaleNameOrder GERMAN = new LocaleNameOrder(Locale.GERMAN);
    private static final LocaleNameOrder TURKISH = new LocaleNameOrder(Locale.forLanguageTag("tr"));

    @Test
    void shouldPutSwedishLettersAfterZ() {

        assertEquals(
                List.of("Anna Berg", "Lars Zetterberg", "Sven Åberg", "Eva Östlund"),
                sorted(SWEDISH, "Eva Östlund", "Sven Åberg", "Lars Zetterberg", "Anna Berg"));
    }

    @Test
    void shouldSortAccentedLettersWithTheirPlainLettersInEnglish() {

        assertEquals(
                List.of("Sven Åberg", "Anna Berg", "Eva Östlund", "Lars Zetterberg"),
                sorted(ENGLISH, "Eva Östlund", "Sven Åberg", "Lars Zetterberg", "Anna Berg"));
    }

    @Test
    void shouldTreatUmlautsAsThePlainLetterInGermanButNotInTurkish() {

        assertEquals(0, compareWithoutFullText(GERMAN, "Hans Müller", "Hans Muller"));
        assertNotEquals(0, compareWithoutFullText(TURKISH, "Hans Müller", "Hans Muller"));
    }

    @Test
    void shouldCompareByLastNameThenGivenNames() {

        assertEquals(
                List.of("Zoe Adams", "Adam Carter", "Adam James Carter", "Beth Carter"),
                sorted(ENGLISH, "Beth Carter", "Zoe Adams", "Adam James Carter", "Adam Carter"));
    }

    @Test
    void shouldIgnoreCase() {
        assertEquals(0, compareWithoutFullText(ENGLISH, "anna smith", "ANNA SMITH"));
    }

    @Test
    void shouldIgnoreHyphensAsTheLanguageRulesDo() {

        // The one rule that differs from NameOrder, where "El-Sayed" comes first.
        assertEquals(
                List.of("Mark Elliott", "Omar El-Sayed"),
                sorted(ENGLISH, "Omar El-Sayed", "Mark Elliott"));
    }

    @Test
    void shouldCompareALastNameOfSeveralWordsWordByWord() {

        assertEquals(
                List.of("De Vries, Jan", "Jan Devries"),
                sorted(ENGLISH, "Jan Devries", "De Vries, Jan"));
    }

    @Test
    void shouldSortAComposedAndADecomposedAccentTheSame() {

        // "é" as one character, and as "e" followed by a combining accent.
        assertEquals(0, compareWithoutFullText(SWEDISH, "Andr\u00E9 Berg", "Andre\u0301 Berg"));
    }

    @Test
    void shouldCompareTheFullTextWhenNamesOtherwiseMatch() {

        assertTrue(ENGLISH.compare(new PersonName("Hans Muller"), new PersonName("Hans Müller")) < 0);
        assertTrue(ENGLISH.compare(new PersonName("Hans Müller"), new PersonName("Hans Muller")) > 0);
    }

    @Test
    void shouldKnowWhichLanguagesHaveRules() {

        assertTrue(LocaleNameOrder.hasRulesFor(Locale.forLanguageTag("sv")));
        assertTrue(LocaleNameOrder.hasRulesFor(Locale.forLanguageTag("de-CH")));
        assertFalse(LocaleNameOrder.hasRulesFor(Locale.forLanguageTag("xx")));
        assertFalse(LocaleNameOrder.hasRulesFor(Locale.ROOT));
    }

    private static List<String> sorted(LocaleNameOrder order, String... names) {

        return new NameSorter(order).sort(Arrays.stream(names).map(PersonName::new).toList())
                .stream()
                .map(PersonName::getFullName)
                .collect(Collectors.toList());
    }

    /** Compares only the words, not the full text that breaks ties. */
    private static int compareWithoutFullText(LocaleNameOrder order, String first, String second) {

        LocaleNameOrder.SortKey a = order.keyOf(new PersonName(first));
        LocaleNameOrder.SortKey b = order.keyOf(new PersonName(second));

        return new LocaleNameOrder.SortKey(a.lastName(), a.givenNames(), "")
                .compareTo(new LocaleNameOrder.SortKey(b.lastName(), b.givenNames(), ""));
    }
}
