package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.model.InvalidNameException;
import com.namesorter.model.PersonName;
import com.namesorter.model.Whitespace;
import com.namesorter.reader.LineSource;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * The valid names in some input lines, given one at a time, with counts of what was read.
 *
 * <p>The counts are complete once {@link #next()} has returned {@code null}.
 */
public class ParsedNames implements NameSource {

    private final LineSource lines;
    private final Consumer<InvalidName> onInvalid;

    private long lineCount;
    private long validCount;
    private long invalidCount;

    ParsedNames(LineSource lines, Consumer<InvalidName> onInvalid) {
        this.lines = lines;
        this.onInvalid = onInvalid;
    }

    @Override
    public PersonName next() throws IOException {

        String line;

        while ((line = lines.readLine()) != null) {

            lineCount++;

            String name = Whitespace.strip(line);

            if (name.isEmpty()) {
                continue;
            }

            try {

                PersonName person = new PersonName(name);

                validCount++;

                return person;

            } catch (InvalidNameException e) {

                invalidCount++;

                onInvalid.accept(new InvalidName(lineCount, name, e.getMessage()));
            }
        }

        return null;
    }

    /** The number of lines read so far, blank lines included. */
    public long getLineCount() {
        return lineCount;
    }

    public long getValidCount() {
        return validCount;
    }

    public long getInvalidCount() {
        return invalidCount;
    }
}
