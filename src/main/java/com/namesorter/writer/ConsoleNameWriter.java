package com.namesorter.writer;

import java.io.IOException;
import java.io.PrintStream;
import com.namesorter.model.PersonName;

/**
 * Prints names one per line, with nothing else, so the output can go to other programs.
 *
 * <p>A {@link PrintStream} never throws: it only records that a write failed. This class checks
 * that record, so that a full disk or a closed pipe is reported instead of ignored.
 */
public class ConsoleNameWriter implements NameWriter {

    private final PrintStream out;

    public ConsoleNameWriter() {
        this(System.out);
    }

    public ConsoleNameWriter(PrintStream out) {
        this.out = out;
    }

    @Override
    public Output open() {

        return new Output() {

            @Override
            public void write(PersonName name) {
                out.println(name.getFullName());
            }

            @Override
            public void commit() throws IOException {

                out.flush();

                // Checked once at the end: checkError() flushes, so calling it for every name
                // would make the output slow.
                if (out.checkError()) {
                    throw new IOException("Could not write the names to standard output");
                }
            }
        };
    }
}
