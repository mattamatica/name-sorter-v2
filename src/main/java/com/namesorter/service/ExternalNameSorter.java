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
 *   <li>Read up to {@code chunkSize} names and sort them in memory with {@link NameSorter}. By
 *       default, the chunk size follows the maximum heap: see {@link #chunkSizeFor(long)}.</li>
 *   <li>If the input ended within the first chunk, that is the result: no files are used.</li>
 *   <li>Otherwise write each sorted chunk to a temporary file (a "run"), and merge the runs as the
 *       result is read. At most {@code maxRunsPerMerge} files are open at once.</li>
 * </ol>
 *
 * <p>The result is the same as an in-memory sort of the whole list, equal names included.
 */
public class ExternalNameSorter {

    /**
     * Heap allowed for each name in a chunk while it is read, keyed and sorted. Measured with
     * both orders: a chunk fails at about 500 bytes of heap a name, and slows down sharply as it
     * gets close to that. 1 KB a name leaves about twice what is needed: 16,384 names in 16 MB,
     * 65,536 in 64 MB.
     */
    static final long HEAP_BYTES_PER_NAME = 1024;

    /** Below this, a small heap would make a very large number of run files. */
    static final int MIN_CHUNK_SIZE = 1_000;

    /**
     * Larger chunks do not make the sort faster. Measured with 5 million names: with Java's
     * default heap and no limit, the whole list was sorted in memory in 27 s, using 3.5 GB; with
     * chunks of 100,000, it took 25 s and used 135 MB.
     */
    static final int MAX_CHUNK_SIZE = 100_000;

    /**
     * Heap to allow for each run file open in a merge. A run's reader has buffers of about 24 KB;
     * the rest is a margin for the merge queue and the garbage collector. 64 runs in an 8 MB heap
     * worked in 44 s with 5 million names.
     */
    static final long MERGE_HEAP_BYTES_PER_RUN = 128 * 1024;

    /** Below this, a tiny heap would need very many merge passes. */
    static final int MIN_RUNS_PER_MERGE = 16;

    /**
     * Well below the default open-file limit of macOS in a normal Terminal (256), with room for
     * the JVM's own files. Linux allows 1,024.
     */
    static final int MAX_RUNS_PER_MERGE = 128;

    private final KeyedOrder<?> order;
    private final NameSorter chunkSorter;
    private final int chunkSize;
    private final int maxRunsPerMerge;
    private final Path temporaryParent;

    public ExternalNameSorter() {
        this(new NameOrder());
    }

    /**
     * Sorts in the given order, in the system's temporary directory, with chunks and merges that
     * fit this JVM's maximum heap: chunks of 100,000 names, or fewer in a heap smaller than about
     * 100 MB, and merges of up to 128 files, or fewer in a heap smaller than 16 MB.
     */
    public ExternalNameSorter(KeyedOrder<?> order) {
        this(order, Runtime.getRuntime().maxMemory());
    }

    private ExternalNameSorter(KeyedOrder<?> order, long maxHeapBytes) {
        this(order, chunkSizeFor(maxHeapBytes), maxRunsPerMergeFor(maxHeapBytes), null);
    }

    /** The number of names to sort at once in a heap of this many bytes. */
    static int chunkSizeFor(long maxHeapBytes) {

        long names = maxHeapBytes / HEAP_BYTES_PER_NAME;

        return (int) Math.max(MIN_CHUNK_SIZE, Math.min(MAX_CHUNK_SIZE, names));
    }

    /** The number of run files to merge at once in a heap of this many bytes. */
    static int maxRunsPerMergeFor(long maxHeapBytes) {

        long runs = maxHeapBytes / MERGE_HEAP_BYTES_PER_RUN;

        return (int) Math.max(MIN_RUNS_PER_MERGE, Math.min(MAX_RUNS_PER_MERGE, runs));
    }

    int chunkSize() {
        return chunkSize;
    }

    int maxRunsPerMerge() {
        return maxRunsPerMerge;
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

        } catch (Throwable e) {

            // Any failure, OutOfMemoryError included, must not leave temporary files behind.
            // The rethrow is precise: only the IOException needs to be declared.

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
