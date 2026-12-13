
package com.namesorter.model;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * A person's name: one to three given names followed by a last name.
 *
 * <p>Names sort by last name, then by each given name in turn. The comparison ignores case and
 * accents ("José" equals "jose"), but keeps hyphens and apostrophes, so "El-Sayed" sorts before
 * "Elliott". {@link java.text.Collator} is not used because it ignores hyphens and would sort
 * "El-Sayed" as "ElSayed", after "Elliott".
 */
public class PersonName implements Comparable<PersonName> {

    private final String lastName;
    private final List<String> givenNames;
    private final String fullName;

    // Comparison keys, made once here instead of on every comparison.
    private final String lastNameKey;
    private final List<String> givenNameKeys;

    public PersonName(String fullName) {

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Name cannot be empty");
        }

        this.fullName = fullName.trim();

        String[] parts = this.fullName.split("\\s+");

        if (parts.length < 2 || parts.length > 4) {
            throw new IllegalArgumentException(
                    "Expected 1-3 given names and a surname");
        }

        this.lastName = parts[parts.length - 1];

        this.givenNames = Arrays.asList(
                Arrays.copyOfRange(parts, 0, parts.length - 1));

        this.lastNameKey = sortKey(lastName);

        this.givenNameKeys = givenNames.stream()
                .map(PersonName::sortKey)
                .collect(Collectors.toList());
    }

    /** Lower-cases a word and removes its accents: "José" becomes "jose". */
    private static String sortKey(String word) {

        String decomposed = Normalizer.normalize(word, Normalizer.Form.NFD);

        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    public String getFullName() {
        return fullName;
    }

    public String getLastName() {
        return lastName;
    }

    public List<String> getGivenNames() {
        return givenNames;
    }

    @Override
    public int compareTo(PersonName other) {

        // Sort by surname
        int result = this.lastNameKey.compareTo(other.lastNameKey);

        if (result != 0) {
            return result;
        }

        // Sort by given names
        int minSize = Math.min(
                this.givenNameKeys.size(),
                other.givenNameKeys.size());

        for (int i = 0; i < minSize; i++) {

            result = this.givenNameKeys.get(i).compareTo(
                    other.givenNameKeys.get(i));

            if (result != 0) {
                return result;
            }
        }

        result = Integer.compare(
                this.givenNames.size(),
                other.givenNames.size());

        if (result != 0) {
            return result;
        }

        return this.fullName.compareToIgnoreCase(
                other.fullName);
    }
}
