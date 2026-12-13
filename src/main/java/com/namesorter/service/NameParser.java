package com.namesorter.service;

import com.namesorter.model.InvalidName;
import com.namesorter.reader.LineSource;

import java.util.function.Consumer;

/**
 * Turns input lines into {@link com.namesorter.model.PersonName}s, one line at a time.
 *
 * <p>Blank lines are skipped. A line that is not a valid name is passed to a handler as an
 * {@link InvalidName}, with its 1-based line number, so that one bad line does not stop the run.
 */
public class NameParser {

    /**
     * Returns the valid names in the lines. The lines are read only as the names are asked for.
     *
     * @param onInvalid called for each invalid line, as soon as it is read
     */
    public ParsedNames parse(LineSource lines, Consumer<InvalidName> onInvalid) {
        return new ParsedNames(lines, onInvalid);
    }
}
