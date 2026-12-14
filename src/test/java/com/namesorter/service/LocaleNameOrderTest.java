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
    void shouldSortAHyphenatedNameAsSeparateWords() {

        // "El", "Sayed" against "Elliott": the shorter word "El" comes first, as in NameOrder.
        // A collator alone would ignore the hyphen and sort "ElSayed" after "Elliott".
        assertEquals(
                List.of("Omar El-Sayed", "Mark Elliott"),
                sorted(ENGLISH, "Mark Elliott", "Omar El-Sayed"));

        assertEquals(
                List.of("Omar El-Sayed", "Mark Elliott"),
                sorted(SWEDISH, "Mark Elliott", "Omar El-Sayed"));
    }

    @Test
    void shouldSortANameWithAnApostropheAsSeparateWords() {

        // "D", "Angelo" before "Dangelo", and "O", "Brien" before "Obama", as in NameOrder.
        assertEquals(
                List.of("Rosa D'Angelo", "Ben Dangelo", "Liam O'Brien", "Ada Obama"),
                sorted(ENGLISH, "Ben Dangelo", "Ada Obama", "Rosa D'Angelo", "Liam O'Brien"));
    }

    @Test
    void shouldTreatTypographicApostrophesAndUnicodeHyphensTheSame() {

        // U+2019 is the apostrophe word processors type; U+2010 and U+2011 are hyphens.
        assertEquals(0, compareWithoutFullText(ENGLISH, "Liam O'Brien", "Liam O\u2019Brien"));
        assertEquals(0, compareWithoutFullText(ENGLISH, "Omar El-Sayed", "Omar El\u2010Sayed"));
        assertEquals(0, compareWithoutFullText(ENGLISH, "Omar El-Sayed", "Omar El\u2011Sayed"));
    }

    @Test
    void shouldSplitAHyphenatedGivenNameToo() {

        assertEquals(
                List.of("Mary-Jane Smith", "Maryanne Smith"),
                sorted(ENGLISH, "Maryanne Smith", "Mary-Jane Smith"));
    }

    @Test
    void shouldIgnoreAHyphenAtTheStartOrEndOfAWord() {
        assertEquals(0, compareWithoutFullText(ENGLISH, "Anna -Smith-", "Anna Smith"));
    }

    @Test
    void shouldBuildOneKeyForEachPartOfAWord() {

        LocaleNameOrder.SortKey key = ENGLISH.keyOf(new PersonName("Mary-Jane El-Sayed"));

        assertEquals(2, key.lastName().size());
        assertEquals(2, key.givenNames().size());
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

    @Test
    void shouldGiveTheSameResultForEitherInputOrderWhenNamesDifferOnlyInCase() {

        List<String> expected = List.of("James Anderson", "james anderson");

        assertEquals(expected, sorted(SWEDISH, "James Anderson", "james anderson"));
        assertEquals(expected, sorted(SWEDISH, "james anderson", "James Anderson"));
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
