package com.namesorter.writer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.namesorter.model.PersonName;

public class CompositeNameWriter implements NameWriter {

    private final List<NameWriter> writers;

    public CompositeNameWriter(List<NameWriter> writers) {

        this.writers = new ArrayList<>(writers);
    }

    @Override
    public void write(List<PersonName> names)
            throws IOException {

        for (NameWriter writer : writers) {
            writer.write(names);
        }
    }
}
