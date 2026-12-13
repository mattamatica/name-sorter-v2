package com.namesorter.reader;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Reads names from standard input, one name per line, with the same rules as
 * {@link FileNameReader}. This is what {@code name-sorter -} uses, so that names can be piped in:
 * {@code cat names.txt | name-sorter -}.
 *
 * <p>Closing the source does not close standard input, because the program does not own it.
 */
public class StandardInputNameReader implements NameReader {

    private final InputStream in;

    public StandardInputNameReader() {
        this(System.in);
    }

    public StandardInputNameReader(InputStream in) {
        this.in = in;
    }

    @Override
    public LineSource open() {

        // A decoder from newDecoder() reports bad UTF-8. The plain charset would replace it
        // with U+FFFD, and the bad name would be sorted without a word.
        InputStreamReader decoded =
                new InputStreamReader(in, StandardCharsets.UTF_8.newDecoder());

        return new Utf8LineSource(new BufferedReader(decoded), "Standard input", false);
    }
}
