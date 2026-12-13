package com.namesorter.writer;

import java.util.List;
import com.namesorter.model.PersonName;

public class ConsoleNameWriter implements NameWriter {

    @Override
    public void write(List<PersonName> names) {

        System.out.println(
                "\n========== SORTED NAMES ==========\n");

        for (PersonName person : names) {
            System.out.println(person.getFullName());
        }

        System.out.println(
                "\nTotal sorted names: " + names.size());
    }
}
