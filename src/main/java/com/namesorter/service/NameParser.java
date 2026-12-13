package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.model.PersonName;
import com.namesorter.model.Whitespace;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns raw input lines into {@link PersonName}s.
 *
 * <p>Blank lines are skipped. A line that is not a valid name is kept as an {@link InvalidName},
 * with its 1-based line number, so that one bad line does not stop the run.
 */
public class NameParser {

    public ParsedNames parse(List<String> lines) {

        List<PersonName> validNames = new ArrayList<>();

        List<InvalidName> invalidNames = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {

            String name = Whitespace.strip(lines.get(i));

            if (name.isEmpty()) {
                continue;
            }

            try {

                validNames.add(new PersonName(name));

            } catch (IllegalArgumentException e) {

                invalidNames.add(new InvalidName(i + 1, name, e.getMessage()));
            }
        }

        return new ParsedNames(lines.size(), validNames, invalidNames);
    }
}
