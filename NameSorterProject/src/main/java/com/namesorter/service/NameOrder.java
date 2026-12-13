package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.text.Normalizer;
import java.util.Comparator;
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
 */
public class NameOrder implements Comparator<PersonName> {

    private static final Pattern ACCENT_MARKS = Pattern.compile("\\p{M}");

    @Override
    public int compare(PersonName first, PersonName second) {

        int result = compareWords(first.getLastName(), second.getLastName());

        if (result != 0) {
            return result;
        }

        result = compareGivenNames(first.getGivenNames(), second.getGivenNames());

        if (result != 0) {
            return result;
        }

        return first.getFullName().compareToIgnoreCase(second.getFullName());
    }

    private static int compareGivenNames(List<String> first, List<String> second) {

        int namesInBoth = Math.min(first.size(), second.size());

        for (int i = 0; i < namesInBoth; i++) {

            int result = compareWords(first.get(i), second.get(i));

            if (result != 0) {
                return result;
            }
        }

        // All the given names they share are equal: fewer given names first.
        return Integer.compare(first.size(), second.size());
    }

    private static int compareWords(String first, String second) {
        return sortKey(first).compareTo(sortKey(second));
    }

    /** Lower-cases a word and removes its accents: "José" becomes "jose". */
    private static String sortKey(String word) {

        String decomposed = Normalizer.normalize(word, Normalizer.Form.NFD);

        return ACCENT_MARKS.matcher(decomposed).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
