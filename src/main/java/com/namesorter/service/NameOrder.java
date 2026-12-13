package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The order names are sorted in: by last name, then by each given name in turn.
 *
 * <ul>
 *   <li>If one person's given names are the start of another's, the shorter name comes first:
 *       "Adam Carter" before "Adam James Carter".</li>
 *   <li>Case and accents are ignored: "José" sorts as "jose".</li>
 *   <li>Hyphens and apostrophes count: "El-Sayed" sorts before "Elliott".</li>
 *   <li>Names that are still equal are compared by their full text, ignoring case, so the
 *       result does not depend on the input order.</li>
 * </ul>
 *
 * <p>{@link java.text.Collator} is not used because it ignores hyphens: it would sort "El-Sayed"
 * as "ElSayed", after "Elliott".
 *
 * <p>The rules are in {@link SortKey}. This class keeps no state, so one instance can be shared
 * and used from several threads.
 */
public class NameOrder implements KeyedOrder<NameOrder.SortKey> {

    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}");

    @Override
    public SortKey keyOf(PersonName name) {

        return new SortKey(
                wordKey(name.getLastName()),
                name.getGivenNames().stream().map(NameOrder::wordKey).toList(),
                name.getFullName());
    }

    /** Lower-cases a word and removes its accents: "José" becomes "jose". */
    private static String wordKey(String word) {

        String decomposed = Normalizer.normalize(word, Normalizer.Form.NFD);

        return ACCENT_MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }

    /**
     * A name prepared for sorting: its last name and given names as word keys, and its full text
     * to break ties.
     */
    public record SortKey(String lastName, List<String> givenNames, String fullName)
            implements Comparable<SortKey> {

        @Override
        public int compareTo(SortKey other) {

            int result = lastName.compareTo(other.lastName);

            if (result != 0) {
                return result;
            }

            result = compareGivenNames(givenNames, other.givenNames);

            if (result != 0) {
                return result;
            }

            return fullName.compareToIgnoreCase(other.fullName);
        }

        private static int compareGivenNames(List<String> first, List<String> second) {

            int namesInBoth = Math.min(first.size(), second.size());

            for (int i = 0; i < namesInBoth; i++) {

                int result = first.get(i).compareTo(second.get(i));

                if (result != 0) {
                    return result;
                }
            }

            // All the given names they share are equal: fewer given names first.
            return Integer.compare(first.size(), second.size());
        }
    }
}
