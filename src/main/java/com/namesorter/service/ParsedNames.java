package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.model.PersonName;

import java.util.List;

/** The result of parsing input lines: the valid names and the lines that were not valid. */
public class ParsedNames {

    private final int lineCount;
    private final List<PersonName> validNames;
    private final List<InvalidName> invalidNames;

    public ParsedNames(
            int lineCount,
            List<PersonName> validNames,
            List<InvalidName> invalidNames) {

        this.lineCount = lineCount;
        this.validNames = List.copyOf(validNames);
        this.invalidNames = List.copyOf(invalidNames);
    }

    /** The number of input lines, blank lines included. */
    public int getLineCount() {
        return lineCount;
    }

    public List<PersonName> getValidNames() {
        return validNames;
    }

    public List<InvalidName> getInvalidNames() {
        return invalidNames;
    }
}
