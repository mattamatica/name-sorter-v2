package com.namesorter.writer;

import java.io.PrintStream;
import java.util.List;
import com.namesorter.model.PersonName;

/** Prints names one per line, with nothing else, so the output can go to other programs. */
public class ConsoleNameWriter implements NameWriter {

    private final PrintStream out;

    public ConsoleNameWriter() {
        this(System.out);
    }

    public ConsoleNameWriter(PrintStream out) {
        this.out = out;
    }

    @Override
    public void write(List<PersonName> names) {

        for (PersonName person : names) {
            out.println(person.getFullName());
        }

        out.flush();
    }
}
