package com.namesorter.reader;

import java.io.IOException;

public interface NameReader {

    /** Opens the input, to be read one line at a time. The caller must close it. */
    LineSource open() throws IOException;
}
