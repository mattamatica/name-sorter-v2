package com.namesorter.service;

import java.io.IOException;

/**
 * Sorts names that arrive one at a time, however many there are. {@link ExternalNameSorter} is
 * the implementation; {@code NameSorterApp} depends only on this interface.
 */
public interface StreamSorter {

    /** Reads every name from the source and returns them sorted. Close the result when done. */
    SortedNames sort(NameSource names) throws IOException;
}
