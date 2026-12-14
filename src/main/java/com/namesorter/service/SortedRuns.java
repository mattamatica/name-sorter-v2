package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Sorted runs of names in temporary files, merged into one sorted order as they are read.
 *
 * <p>Each run is one name per line, in UTF-8. When two names are equal in the order, the one from
 * the earlier run comes first. Runs are written in input order, so the merge is stable, like the
 * in-memory sort.
 *
 * <p>Closing deletes the temporary directory and every file in it.
 */
final class SortedRuns implements SortedNames {

    private final KeyedOrder<?> order;
    private final Path directory;
    /** Readers not yet read to the end, so that closing this object can close them. */
    private final List<BufferedReader> openReaders = new ArrayList<>();

    private List<Path> runs = new ArrayList<>();
    private int filesCreated;

    /** @param parent where to make the temporary directory; {@code null} for the system default */
    SortedRuns(KeyedOrder<?> order, Path parent) throws IOException {

        this.order = order;

        this.directory = parent == null
                ? Files.createTempDirectory("name-sorter-")
                : Files.createTempDirectory(parent, "name-sorter-");
    }

    /** Adds a run. The names must already be sorted. */
    void add(List<PersonName> sortedNames) throws IOException {
        runs.add(writeRun(sortedNames));
    }

    /**
     * Merges groups of runs into longer runs until there are at most {@code maxRuns}, so that
     * reading the result keeps no more than {@code maxRuns} files open at once.
     */
    void mergeUntilAtMost(int maxRuns) throws IOException {

        while (runs.size() > maxRuns) {

            List<Path> merged = new ArrayList<>();

            for (int start = 0; start < runs.size(); start += maxRuns) {

                List<Path> group = runs.subList(start, Math.min(start + maxRuns, runs.size()));

                if (group.size() == 1) {
                    merged.add(group.get(0));
                    continue;
                }

                try {
                    merged.add(writeRun(() -> merge(group)));
                } catch (UncheckedIOException e) {
                    throw e.getCause();
                }

                for (Path run : group) {
                    Files.delete(run);
                }
            }

            runs = merged;
        }
    }

    /** For tests: the readers that closing this object would still have to close. */
    int openReaderCount() {
        return openReaders.size();
    }

    @Override
    public Iterator<PersonName> iterator() {
        return merge(runs);
    }

    @Override
    public void close() throws IOException {

        IOException failure = null;

        for (BufferedReader reader : openReaders) {
            try {
                reader.close();
            } catch (IOException e) {
                failure = addTo(failure, e);
            }
        }

        openReaders.clear();

        try (Stream<Path> files = Files.list(directory)) {
            for (Path file : (Iterable<Path>) files::iterator) {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException e) {
                    failure = addTo(failure, e);
                }
            }
        }

        try {
            Files.deleteIfExists(directory);
        } catch (IOException e) {
            failure = addTo(failure, e);
        }

        if (failure != null) {
            throw failure;
        }
    }

    private Path writeRun(Iterable<PersonName> sortedNames) throws IOException {

        filesCreated++;

        Path run = directory.resolve("run-" + filesCreated + ".txt");

        try (BufferedWriter out = Files.newBufferedWriter(run, StandardCharsets.UTF_8)) {

            for (PersonName name : sortedNames) {
                out.write(name.getFullName());
                out.write('\n');
            }
        }

        return run;
    }

    private Iterator<PersonName> merge(List<Path> group) {
        return new Merge<>(order, open(group), openReaders::remove);
    }

    private List<BufferedReader> open(List<Path> group) {

        List<BufferedReader> readers = new ArrayList<>();

        try {

            for (Path run : group) {
                BufferedReader reader = Files.newBufferedReader(run, StandardCharsets.UTF_8);
                openReaders.add(reader);
                readers.add(reader);
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return readers;
    }

    private static IOException addTo(IOException failure, IOException next) {

        if (failure == null) {
            return next;
        }

        failure.addSuppressed(next);

        return failure;
    }

    /**
     * A k-way merge: a priority queue holds the next name from each run, and the smallest is
     * taken each time. Each name's key is built once, when it is read.
     */
    private static final class Merge<K extends Comparable<? super K>>
            implements Iterator<PersonName> {

        private final KeyedOrder<K> order;
        private final List<BufferedReader> runs;
        private final Consumer<BufferedReader> whenClosed;
        private final PriorityQueue<Head<K>> heads = new PriorityQueue<>();

        /** @param whenClosed told about each reader as the merge closes it, at the end of its run */
        Merge(KeyedOrder<K> order, List<BufferedReader> runs, Consumer<BufferedReader> whenClosed) {

            this.order = order;
            this.runs = runs;
            this.whenClosed = whenClosed;

            for (int run = 0; run < runs.size(); run++) {
                readNext(run);
            }
        }

        @Override
        public boolean hasNext() {
            return !heads.isEmpty();
        }

        @Override
        public PersonName next() {

            Head<K> smallest = heads.poll();

            if (smallest == null) {
                throw new NoSuchElementException();
            }

            readNext(smallest.run());

            return smallest.name();
        }

        private void readNext(int run) {

            try {

                String line = runs.get(run).readLine();

                if (line == null) {

                    runs.get(run).close();

                    // Lets SortedRuns forget the reader, so its buffers can be freed. A merge in
                    // several passes opens hundreds of readers, about 24 KB each.
                    whenClosed.accept(runs.get(run));

                    return;
                }

                PersonName name = new PersonName(line);

                heads.add(new Head<>(order.keyOf(name), run, name));

            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /** The next name of one run. Equal keys are ordered by run, to keep the merge stable. */
    private record Head<K extends Comparable<? super K>>(K key, int run, PersonName name)
            implements Comparable<Head<K>> {

        @Override
        public int compareTo(Head<K> other) {

            int result = key.compareTo(other.key);

            return result != 0 ? result : Integer.compare(run, other.run);
        }
    }
}
