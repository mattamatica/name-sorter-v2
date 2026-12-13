package com.namesorter.writer;

import java.io.IOException;
import com.namesorter.model.PersonName;

/**
 * Writes names somewhere, in the order given.
 *
 * <p>The names are an {@link Iterable}, not a list, so that a list too long for memory can be
 * written as it is read. A writer goes through them once.
 */
public interface NameWriter {

    void write(Iterable<PersonName> names) throws IOException;
}
