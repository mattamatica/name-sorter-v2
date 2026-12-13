package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.io.IOException;

/** Names given one at a time, so that the whole list never has to be in memory. */
@FunctionalInterface
public interface NameSource {

    /** Returns the next name, or {@code null} when there are no more. */
    PersonName next() throws IOException;
}
