
package com.namesorter.model;

import java.text.Collator;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class PersonName implements Comparable<PersonName> {

    private final String lastName;
    private final List<String> givenNames;
    private final String fullName;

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

        Collator collator = Collator.getInstance(Locale.ROOT);

        collator.setStrength(Collator.PRIMARY);

        // Sort by surname
        int result = collator.compare(
                this.lastName,
                other.lastName);

        if (result != 0) {
            return result;
        }

        // Sort by given names
        int minSize = Math.min(
                this.givenNames.size(),
                other.givenNames.size());

        for (int i = 0; i < minSize; i++) {

            result = collator.compare(
                    this.givenNames.get(i),
                    other.givenNames.get(i));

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
