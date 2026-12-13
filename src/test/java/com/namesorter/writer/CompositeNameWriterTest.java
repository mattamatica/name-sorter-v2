
package com.namesorter.writer;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class CompositeNameWriterTest {

    @Test
    void shouldWriteToMultipleWriters() throws IOException {

        List<String> firstOutput = new ArrayList<>();
        List<String> secondOutput = new ArrayList<>();

        NameWriter firstWriter = names -> {

            for (PersonName person : names) {
                firstOutput.add(person.getFullName());
            }
        };

        NameWriter secondWriter = names -> {

            for (PersonName person : names) {
                secondOutput.add(person.getFullName());
            }
        };

        CompositeNameWriter composite =
            new CompositeNameWriter(
                Arrays.asList(
                    firstWriter,
                    secondWriter
                )
            );

        List<PersonName> names = Arrays.asList(
            new PersonName("James Anderson"),
            new PersonName("Olivia Bennett")
        );

        composite.write(names);

        assertEquals(2, firstOutput.size());
        assertEquals(2, secondOutput.size());

        assertEquals(firstOutput, secondOutput);
    }

    @Test
    void shouldSupportEmptyWriterList() throws IOException {

        CompositeNameWriter composite =
            new CompositeNameWriter(
                new ArrayList<>()
            );

        assertDoesNotThrow(
            () -> composite.write(new ArrayList<>())
        );
    }

    @Test
    void shouldPropagateWriterIOException() {

        NameWriter failingWriter = names -> {
            throw new IOException("Simulated write failure");
        };

        CompositeNameWriter composite =
            new CompositeNameWriter(
                Arrays.asList(failingWriter)
            );

        assertThrows(
            IOException.class,
            () -> composite.write(
                Arrays.asList(
                    new PersonName("James Anderson")
                )
            )
        );
    }

    @Test
    void shouldStillWriteToLaterWritersWhenOneFails() {

        List<String> laterOutput = new ArrayList<>();

        NameWriter failingWriter = names -> {
            throw new IOException("console closed");
        };

        NameWriter laterWriter = names -> {

            for (PersonName person : names) {
                laterOutput.add(person.getFullName());
            }
        };

        CompositeNameWriter composite =
            new CompositeNameWriter(
                Arrays.asList(failingWriter, laterWriter));

        IOException thrown = assertThrows(
            IOException.class,
            () -> composite.write(
                List.of(new PersonName("James Anderson"))));

        assertEquals("console closed", thrown.getMessage());
        assertEquals(List.of("James Anderson"), laterOutput);
    }

    @Test
    void shouldThrowTheFirstFailureAndKeepTheOthers() {

        NameWriter firstFailing = names -> {
            throw new IOException("first");
        };

        NameWriter secondFailing = names -> {
            throw new IOException("second");
        };

        CompositeNameWriter composite =
            new CompositeNameWriter(
                Arrays.asList(firstFailing, secondFailing));

        IOException thrown = assertThrows(
            IOException.class,
            () -> composite.write(new ArrayList<>()));

        assertEquals("first", thrown.getMessage());
        assertEquals(1, thrown.getSuppressed().length);
        assertEquals("second", thrown.getSuppressed()[0].getMessage());
    }
}
