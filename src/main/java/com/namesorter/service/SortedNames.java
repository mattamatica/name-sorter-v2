package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.io.Closeable;
import java.util.Iterator;
import java.util.List;

/**
 * Names in sorted order. They can be iterated more than once. Close the result when done, to free
 * any temporary files.
 *
 * <p>If the names are read from disk, an iterator throws {@link java.io.UncheckedIOException} when
 * a read fails, because {@link java.util.Iterator} cannot throw checked exceptions.
 */
public interface SortedNames extends Iterable<PersonName>, Closeable {

    /** Names that are already sorted and in memory. Closing them does nothing. */
    static SortedNames of(List<PersonName> sorted) {

        List<PersonName> names = List.copyOf(sorted);

        return new SortedNames() {

            @Override
            public Iterator<PersonName> iterator() {
                return names.iterator();
            }

            @Override
            public void close() {
            }
        };
    }
}
