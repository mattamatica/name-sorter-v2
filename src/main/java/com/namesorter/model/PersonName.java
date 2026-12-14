package com.namesorter.model;

import java.util.Arrays;
import java.util.List;

/**
 * A person's name, in one of two forms:
 *
 * <ul>
 *   <li>One to three given names followed by a one-word last name: {@code Ludwig van Beethoven}.
 *       The last word is the last name.</li>
 *   <li>The last name, a comma, then one to three given names: {@code van Beethoven, Ludwig}.
 *       Everything before the comma is the last name, so a last name can have more than one
 *       word. This is the only way to show where a multi-word last name starts.</li>
 * </ul>
 *
 * <p>The full name is kept as it was written, so a name is read back the same way from a file.
 * The constructor throws {@link InvalidNameException} for text that is not such a name. The order names are sorted in is defined
 * separately, by {@link com.namesorter.service.NameOrder}.
 */
public class PersonName {

    private static final char LAST_NAME_SEPARATOR = ',';

    private final String lastName;
    private final List<String> givenNames;
    private final String fullName;

    public PersonName(String fullName) {

        if (fullName == null) {
            throw new IllegalArgumentException("fullName must not be null");
        }

        if (Whitespace.strip(fullName).isEmpty()) {
            throw new InvalidNameException(
                    "Name cannot be empty");
        }

        this.fullName = Whitespace.strip(fullName);

        int comma = this.fullName.indexOf(LAST_NAME_SEPARATOR);

        if (comma < 0) {

            String[] parts = Whitespace.words(this.fullName);

            if (parts.length < 2 || parts.length > 4) {
                throw new InvalidNameException(
                        "Expected 1-3 given names and a surname");
            }

            this.lastName = parts[parts.length - 1];

            this.givenNames = List.of(
                    Arrays.copyOfRange(parts, 0, parts.length - 1));

        } else {

            if (this.fullName.indexOf(LAST_NAME_SEPARATOR, comma + 1) >= 0) {
                throw new InvalidNameException(
                        "Expected at most one comma");
            }

            String last = Whitespace.strip(this.fullName.substring(0, comma));
            String given = Whitespace.strip(this.fullName.substring(comma + 1));

            if (last.isEmpty()) {
                throw new InvalidNameException(
                        "Expected a surname before the comma");
            }

            String[] givenParts = given.isEmpty() ? new String[0] : Whitespace.words(given);

            if (givenParts.length < 1 || givenParts.length > 3) {
                throw new InvalidNameException(
                        "Expected 1-3 given names after the comma");
            }

            // One space between the words, whatever spaces the text had.
            this.lastName = String.join(" ", Whitespace.words(last));

            this.givenNames = List.of(givenParts);
        }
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
