package com.namesorter.reader;

import java.io.Closeable;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

/**
 * Lines of input, read one at a time, so that the whole input never has to be in memory.
 * Close it when done.
 */
public interface LineSource extends Closeable {

    /** Returns the next line, without its line ending, or {@code null} at the end of the input. */
    String readLine() throws IOException;

    /** A source of lines that are already in memory. Closing it does nothing. */
    static LineSource of(List<String> lines) {

        Iterator<String> remaining = List.copyOf(lines).iterator();

        return new LineSource() {

            @Override
            public String readLine() {
                return remaining.hasNext() ? remaining.next() : null;
            }

            @Override
            public void close() {
            }
        };
    }
}
