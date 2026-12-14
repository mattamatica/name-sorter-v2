package com.namesorter.writer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.namesorter.model.PersonName;

/**
 * Sends the names to several writers, in order.
 *
 * <p>The names are read once: each name goes to every writer's output before the next name is
 * read. A list sorted with temporary files is then read from disk only once, however many
 * writers there are.
 *
 * <p>Every writer is tried even if another one fails, so that, for example, a closed console
 * pipe does not stop the output file from being written. A writer that fails gets no more names.
 * The first failure is thrown, with any later ones attached as suppressed exceptions.
 */
public class CompositeNameWriter implements NameWriter {

    private final List<NameWriter> writers;

    public CompositeNameWriter(List<NameWriter> writers) {

        this.writers = new ArrayList<>(writers);
    }

    @Override
    public Output open() {
        return new FanOut(writers);
    }

    private static final class FanOut implements Output {

        private final List<Output> opened = new ArrayList<>();
        private final List<Output> working = new ArrayList<>();
        private IOException failure;

        FanOut(List<NameWriter> writers) {

            for (NameWriter writer : writers) {

                try {

                    Output output = writer.open();

                    opened.add(output);
                    working.add(output);

                } catch (IOException e) {
                    fail(e);
                }
            }
        }

        @Override
        public void write(PersonName name) throws IOException {

            for (Iterator<Output> outputs = working.iterator(); outputs.hasNext(); ) {

                try {
                    outputs.next().write(name);
                } catch (IOException e) {
                    fail(e);
                    outputs.remove();
                }
            }

            // Every writer has failed: stop reading the names.
            if (working.isEmpty() && failure != null) {
                throw failure;
            }
        }

        @Override
        public void commit() throws IOException {

            for (Output output : working) {

                try {
                    output.commit();
                } catch (IOException e) {
                    fail(e);
                }
            }

            if (failure != null) {
                throw failure;
            }
        }

        @Override
        public void close() throws IOException {

            IOException closeFailure = null;

            for (Output output : opened) {

                try {
                    output.close();
                } catch (IOException e) {

                    if (closeFailure == null) {
                        closeFailure = e;
                    } else {
                        closeFailure.addSuppressed(e);
                    }
                }
            }

            if (closeFailure != null) {
                throw closeFailure;
            }
        }

        private void fail(IOException e) {

            if (failure == null) {
                failure = e;
            } else if (failure != e) {
                failure.addSuppressed(e);
            }
        }
    }
}
