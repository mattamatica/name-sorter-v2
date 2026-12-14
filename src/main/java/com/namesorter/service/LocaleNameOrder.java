package com.namesorter.service;

import com.namesorter.model.PersonName;
import com.namesorter.model.Whitespace;

import java.text.Collator;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The order names are sorted in, using the alphabet and rules of one language.
 *
 * <p>The structure is the same as {@link NameOrder}: by last name, then by each given name in
 * turn, with fewer given names first, and the full text, ignoring case, to break ties. Each word
 * is compared with a {@link Collator} for the language, so:
 *
 * <ul>
 *   <li>Letters sort where the language puts them. In Swedish, "Å" and "Ö" come after "Z"; in
 *       German and English, "Ö" sorts as "O".</li>
 *   <li>Differences in case, and accents that the language does not treat as separate letters,
 *       are ignored.</li>
 *   <li>Hyphens and apostrophes are ignored, as the language rules say: "El-Sayed" sorts as
 *       "ElSayed", after "Elliott". This is the one rule that differs from {@link NameOrder}.</li>
 *   <li>A last name of several words is compared word by word, as in {@link NameOrder}:
 *       "De Vries" before "Devries".</li>
 * </ul>
 *
 * <p>Each word's key is stored as the collator's bytes, which are smaller than a
 * {@link java.text.CollationKey} object and compare the same way. Collator methods are
 * synchronized, so one instance can be shared between threads.
 */
public class LocaleNameOrder implements KeyedOrder<LocaleNameOrder.SortKey> {

    private final Locale locale;
    private final Collator collator;

    public LocaleNameOrder(Locale locale) {

        this.locale = locale;

        this.collator = Collator.getInstance(locale);

        // Case and accents only matter where the language treats them as separate letters.
        collator.setStrength(Collator.PRIMARY);

        // "é" typed as one character or as "e" plus an accent mark sorts the same.
        collator.setDecomposition(Collator.CANONICAL_DECOMPOSITION);
    }

    /** Whether Java has sort rules for this locale's language. Without them, it uses a default. */
    public static boolean hasRulesFor(Locale locale) {

        return !locale.getLanguage().isEmpty()
                && Arrays.stream(Collator.getAvailableLocales())
                        .anyMatch(available -> available.getLanguage().equals(locale.getLanguage()));
    }

    public Locale getLocale() {
        return locale;
    }

    @Override
    public SortKey keyOf(PersonName name) {

        return new SortKey(
                wordKeys(Arrays.asList(Whitespace.words(name.getLastName()))),
                wordKeys(name.getGivenNames()),
                name.getFullName());
    }

    private List<byte[]> wordKeys(List<String> words) {

        return words.stream()
                .map(word -> collator.getCollationKey(word).toByteArray())
                .toList();
    }

    /**
     * A name prepared for sorting: the collator's key for each word of the last name and of the
     * given names, and the full text to break ties.
     */
    public record SortKey(List<byte[]> lastName, List<byte[]> givenNames, String fullName)
            implements Comparable<SortKey> {

        @Override
        public int compareTo(SortKey other) {

            int result = WordLists.compare(lastName, other.lastName, Arrays::compareUnsigned);

            if (result != 0) {
                return result;
            }

            result = WordLists.compare(givenNames, other.givenNames, Arrays::compareUnsigned);

            if (result != 0) {
                return result;
            }

            return fullName.compareToIgnoreCase(other.fullName);
        }
    }
}
