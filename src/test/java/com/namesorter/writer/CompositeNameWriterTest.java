package com.namesorter.writer;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CompositeNameWriterTest {

    private static final List<PersonName> NAMES = List.of(
            new PersonName("James Anderson"),
            new PersonName("Olivia Bennett"));

    /** What one fake writer received, and whether it was committed and closed. */
    private static final class Recorder implements NameWriter {

        final List<String> names = new ArrayList<>();
        boolean committed;
        boolean closed;

        @Override
        public Output open() {

            return new Output() {

                @Override
                public void write(PersonName name) {
                    names.add(name.getFullName());
                }

                @Override
                public void commit() {
                    committed = true;
                }

                @Override
                public void close() {
                    closed = true;
                }
            };
        }
    }

    @Test
    void shouldWriteToMultipleWriters() throws IOException {

        Recorder first = new Recorder();
        Recorder second = new Recorder();

        new CompositeNameWriter(List.of(first, second)).write(NAMES);

        assertEquals(List.of("James Anderson", "Olivia Bennett"), first.names);
        assertEquals(first.names, second.names);
        assertTrue(first.committed && second.committed);
        assertTrue(first.closed && second.closed);
    }

    @Test
    void shouldReadTheNamesOnlyOnce() throws IOException {

        AtomicInteger reads = new AtomicInteger();

        Iterable<PersonName> countedNames = () -> {
            reads.incrementAndGet();
            return NAMES.iterator();
        };

        Recorder first = new Recorder();
        Recorder second = new Recorder();

        new CompositeNameWriter(List.of(first, second)).write(countedNames);

        assertEquals(1, reads.get());
        assertEquals(2, second.names.size());
    }

    @Test
    void shouldSupportEmptyWriterList() {

        CompositeNameWriter composite = new CompositeNameWriter(new ArrayList<>());

        assertDoesNotThrow(() -> composite.write(NAMES));
    }

    @Test
    void shouldPropagateWriterIOException() {

        NameWriter failingWriter = () -> {
            throw new IOException("Simulated write failure");
        };

        CompositeNameWriter composite = new CompositeNameWriter(List.of(failingWriter));

        assertThrows(IOException.class, () -> composite.write(NAMES));
    }

    @Test
    void shouldStillWriteToLaterWritersWhenOneCannotOpen() {

        NameWriter failingWriter = () -> {
            throw new IOException("console closed");
        };

        Recorder later = new Recorder();

        IOException thrown = assertThrows(
                IOException.class,
                () -> new CompositeNameWriter(List.of(failingWriter, later)).write(NAMES));

        assertEquals("console closed", thrown.getMessage());
        assertEquals(List.of("James Anderson", "Olivia Bennett"), later.names);
        assertTrue(later.committed);
    }

    @Test
    void shouldStopWritingToAWriterThatFailsButNotToTheOthers() {

        AtomicInteger attempts = new AtomicInteger();

        NameWriter failsOnFirstName = () -> name -> {
            attempts.incrementAndGet();
            throw new IOException("disk full");
        };

        Recorder other = new Recorder();

        IOException thrown = assertThrows(
                IOException.class,
                () -> new CompositeNameWriter(List.of(failsOnFirstName, other)).write(NAMES));

        assertEquals("disk full", thrown.getMessage());
        assertEquals(1, attempts.get());
        assertEquals(2, other.names.size());
        assertTrue(other.committed);
    }

    @Test
    void shouldStopReadingWhenEveryWriterHasFailed() {

        AtomicInteger namesRead = new AtomicInteger();

        Iterable<PersonName> countedNames = () -> new Iterator<>() {

            private final Iterator<PersonName> names = NAMES.iterator();

            @Override
            public boolean hasNext() {
                return names.hasNext();
            }

            @Override
            public PersonName next() {
                namesRead.incrementAndGet();
                return names.next();
            }
        };

        NameWriter failsOnFirstName = () -> name -> {
            throw new IOException("disk full");
        };

        assertThrows(
                IOException.class,
                () -> new CompositeNameWriter(List.of(failsOnFirstName)).write(countedNames));

        assertEquals(1, namesRead.get());
    }

    @Test
    void shouldReportAFailureAtCommitAfterTheOthersAreCommitted() {

        NameWriter failsAtCommit = () -> new NameWriter.Output() {

            @Override
            public void write(PersonName name) {
            }

            @Override
            public void commit() throws IOException {
                throw new IOException("Could not write the names to standard output");
            }
        };

        Recorder file = new Recorder();

        IOException thrown = assertThrows(
                IOException.class,
                () -> new CompositeNameWriter(List.of(failsAtCommit, file)).write(NAMES));

        assertEquals("Could not write the names to standard output", thrown.getMessage());
        assertTrue(file.committed);
    }

    @Test
    void shouldCloseWithoutCommittingWhenTheNamesFailPartway() {

        Iterable<PersonName> failingNames = () -> new Iterator<>() {

            private boolean first = true;

            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public PersonName next() {

                if (first) {
                    first = false;
                    return NAMES.get(0);
                }

                throw new UncheckedIOException(new IOException("run file unreadable"));
            }
        };

        Recorder writer = new Recorder();

        assertThrows(
                UncheckedIOException.class,
                () -> new CompositeNameWriter(List.of(writer)).write(failingNames));

        assertEquals(List.of("James Anderson"), writer.names);
        assertFalse(writer.committed);
        assertTrue(writer.closed);
    }

    @Test
    void shouldThrowTheFirstFailureAndKeepTheOthers() {

        NameWriter firstFailing = () -> {
            throw new IOException("first");
        };

        NameWriter secondFailing = () -> {
            throw new IOException("second");
        };

        IOException thrown = assertThrows(
                IOException.class,
                () -> new CompositeNameWriter(List.of(firstFailing, secondFailing))
                        .write(new ArrayList<>()));

        assertEquals("first", thrown.getMessage());
        assertEquals(1, thrown.getSuppressed().length);
        assertEquals("second", thrown.getSuppressed()[0].getMessage());
    }
}
