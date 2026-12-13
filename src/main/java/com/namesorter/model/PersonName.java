
package com.namesorter.model;

import java.util.Arrays;
import java.util.List;

/**
 * A person's name: one to three given names followed by a last name.
 *
 * <p>The constructor rejects text that is not such a name. The order names are sorted in is
 * defined separately, by {@link com.namesorter.service.NameOrder}.
 */
public class PersonName {

    private final String lastName;
    private final List<String> givenNames;
    private final String fullName;

    public PersonName(String fullName) {

        if (fullName == null || Whitespace.strip(fullName).isEmpty()) {
            throw new IllegalArgumentException(
                    "Name cannot be empty");
        }

        this.fullName = Whitespace.strip(fullName);

        String[] parts = Whitespace.words(this.fullName);

        if (parts.length < 2 || parts.length > 4) {
            throw new IllegalArgumentException(
                    "Expected 1-3 given names and a surname");
        }

        this.lastName = parts[parts.length - 1];

        this.givenNames = List.of(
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

    /** Two names are equal when their text is the same. */
    @Override
    public boolean equals(Object other) {

        if (this == other) {
            return true;
        }

        if (!(other instanceof PersonName)) {
            return false;
        }

        return fullName.equals(((PersonName) other).fullName);
    }

    @Override
    public int hashCode() {
        return fullName.hashCode();
    }

    @Override
    public String toString() {
        return fullName;
    }
}
