package com.namesorter.writer;

import java.io.Closeable;
import java.io.IOException;
import com.namesorter.model.PersonName;

/**
 * Writes names somewhere, in the order given.
 *
 * <p>A writer opens an {@link Output} that takes one name at a time. This lets
 * {@link CompositeNameWriter} read a long list once and give each name to several outputs, and
 * lets a list too long for memory be written as it is read.
 */
public interface NameWriter {

    /** Starts the output. Nothing is final until {@link Output#commit()}. */
    Output open() throws IOException;

    /** Writes all the names, then commits them. */
    default void write(Iterable<PersonName> names) throws IOException {

        try (Output output = open()) {

            for (PersonName name : names) {
                output.write(name);
            }

            output.commit();
        }
    }

    /**
     * One output in progress. Give it the names in order, then commit it. Closing it without a
     * commit discards what was written, where the output can: a file is left as it was.
     */
    interface Output extends Closeable {

        void write(PersonName name) throws IOException;

        /** Finishes the output and reports any failure that is not yet reported. */
        default void commit() throws IOException {
        }

        /** Frees the output. After a commit, it does nothing more. */
        @Override
        default void close() throws IOException {
        }
    }
}
