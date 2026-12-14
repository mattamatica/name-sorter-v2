package com.namesorter.service;

import com.namesorter.model.PersonName;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Sorts any number of names, even more than fit in memory, using an external merge sort.
 *
 * <ol>
 *   <li>Read up to {@code chunkSize} names and sort them in memory with {@link NameSorter}.</li>
 *   <li>If the input ended within the first chunk, that is the result: no files are used.</li>
 *   <li>Otherwise write each sorted chunk to a temporary file (a "run"), and merge the runs as the
 *       result is read. At most {@code maxRunsPerMerge} files are open at once.</li>
 * </ol>
 *
 * <p>The result is the same as an in-memory sort of the whole list, equal names included.
 */
public class ExternalNameSorter {

    /** Sorting a chunk of this size fits in a 64 MB heap. (Measured: 32 MB is not enough.) */
    public static final int DEFAULT_CHUNK_SIZE = 100_000;

    /** Well below the default open-file limit of macOS (256) and Linux (1,024). */
    public static final int DEFAULT_MAX_RUNS_PER_MERGE = 64;

    private final KeyedOrder<?> order;
    private final NameSorter chunkSorter;
    private final int chunkSize;
    private final int maxRunsPerMerge;
    private final Path temporaryParent;

    public ExternalNameSorter() {
        this(new NameOrder());
    }

    /** Sorts in the given order, with the default chunk size and temporary directory. */
    public ExternalNameSorter(KeyedOrder<?> order) {
        this(order, DEFAULT_CHUNK_SIZE, DEFAULT_MAX_RUNS_PER_MERGE, null);
    }

    /**
     * @param temporaryParent where to put the temporary run files; {@code null} for the system's
     *                        temporary directory
     */
    public ExternalNameSorter(
            KeyedOrder<?> order,
            int chunkSize,
            int maxRunsPerMerge,
            Path temporaryParent) {

        if (chunkSize < 1) {
            throw new IllegalArgumentException("chunkSize must be at least 1");
        }

        if (maxRunsPerMerge < 2) {
            throw new IllegalArgumentException("maxRunsPerMerge must be at least 2");
        }

        this.order = order;
        this.chunkSorter = new NameSorter(order);
        this.chunkSize = chunkSize;
        this.maxRunsPerMerge = maxRunsPerMerge;
        this.temporaryParent = temporaryParent;
    }

    /** Reads every name from the source and returns them sorted. Close the result when done. */
    public SortedNames sort(NameSource names) throws IOException {

        List<PersonName> chunk = new ArrayList<>();

        SortedRuns runs = null;

        try {

            PersonName name;

            while ((name = names.next()) != null) {

                chunk.add(name);

                if (chunk.size() == chunkSize) {

                    if (runs == null) {
                        runs = new SortedRuns(order, temporaryParent);
                    }

                    runs.add(chunkSorter.sort(chunk));

                    chunk.clear();
                }
            }

            if (runs == null) {
                return SortedNames.of(chunkSorter.sort(chunk));
            }

            if (!chunk.isEmpty()) {
                runs.add(chunkSorter.sort(chunk));
            }

            runs.mergeUntilAtMost(maxRunsPerMerge);

            return runs;

        } catch (IOException | RuntimeException e) {

            if (runs != null) {
                try {
                    runs.close();
                } catch (IOException closeFailure) {
                    e.addSuppressed(closeFailure);
                }
            }

            throw e;
        }
    }
}
