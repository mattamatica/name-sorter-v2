package com.namesorter.writer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.namesorter.model.PersonName;

/**
 * Sends the names to several writers, in order.
 *
 * <p>Each writer goes through the names separately, so the names must be iterable more than once.
 *
 * <p>Every writer is tried even if an earlier one fails, so that, for example, a closed console
 * pipe does not stop the output file from being written. The first failure is then thrown, with
 * any later ones attached as suppressed exceptions.
 */
public class CompositeNameWriter implements NameWriter {

    private final List<NameWriter> writers;

    public CompositeNameWriter(List<NameWriter> writers) {

        this.writers = new ArrayList<>(writers);
    }

    @Override
    public void write(Iterable<PersonName> names)
            throws IOException {

        IOException firstFailure = null;

        for (NameWriter writer : writers) {

            try {

                writer.write(names);

            } catch (IOException e) {

                if (firstFailure == null) {
                    firstFailure = e;
                } else {
                    firstFailure.addSuppressed(e);
                }
            }
        }

        if (firstFailure != null) {
            throw firstFailure;
        }
    }
}
