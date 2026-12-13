package com.namesorter.app;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;

import com.namesorter.model.InvalidName;

import com.namesorter.reader.LineSource;
import com.namesorter.reader.NameReader;
import com.namesorter.reader.FileNameReader;

import com.namesorter.service.NameParser;
import com.namesorter.service.ExternalNameSorter;
import com.namesorter.service.ParsedNames;
import com.namesorter.service.SortedNames;

import com.namesorter.writer.NameWriter;
import com.namesorter.writer.ConsoleNameWriter;
import com.namesorter.writer.FileNameWriter;
import com.namesorter.writer.CompositeNameWriter;

/**
 * Command-line entry point: {@code name-sorter <input-file> [output-file]}.
 *
 * <p>Standard output holds only the sorted names. Invalid lines, the summary and errors go to
 * standard error. {@link #run()} returns {@link #SUCCESS}, or {@link #FILE_ERROR} if the input
 * cannot be read or the output cannot be written.
 *
 * <p>The names are never all in memory at once: lines are read one at a time, and a list too long
 * for memory is sorted with temporary files (see {@link ExternalNameSorter}).
 */
public class NameSorterApp {

    public static final int SUCCESS = 0;
    public static final int USAGE_ERROR = 1;
    public static final int FILE_ERROR = 2;

    private final NameReader reader;
    private final NameParser parser;
    private final ExternalNameSorter sorter;
    private final NameWriter writer;
    private final PrintStream messages;

    private boolean invalidHeaderPrinted;

    public NameSorterApp(
            NameReader reader,
            NameParser parser,
            ExternalNameSorter sorter,
            NameWriter writer) {

        this(reader, parser, sorter, writer, System.err);
    }

    /** @param messages where to report invalid lines, the summary and errors */
    public NameSorterApp(
            NameReader reader,
            NameParser parser,
            ExternalNameSorter sorter,
            NameWriter writer,
            PrintStream messages) {

        this.reader = reader;
        this.parser = parser;
        this.sorter = sorter;
        this.writer = writer;
        this.messages = messages;
    }

    /** Reads, sorts and writes the names. Returns the exit code for the program. */
    public int run() {

        invalidHeaderPrinted = false;

        // Step 1: Read names, one line at a time
        try (LineSource lines = reader.open()) {

            // Step 2: Validate names, and report invalid lines as they are read
            ParsedNames names = parser.parse(lines, this::printInvalidName);

            // Step 3: Sort names, using temporary files if they do not fit in memory
            try (SortedNames sorted = sorter.sort(names)) {

                // Step 4: Write results
                writer.write(sorted);
            }

            // Step 5: Display summary
            printSummary(
                    names.getLineCount(),
                    names.getValidCount(),
                    names.getInvalidCount());

            return SUCCESS;

        } catch (IOException e) {

            return fileError(e);

        } catch (UncheckedIOException e) {

            // Reading the sorted names back from a temporary file failed.
            return fileError(e.getCause());
        }
    }

    private int fileError(IOException e) {

        messages.println(
                "File error: " + e.getMessage());

        return FILE_ERROR;
    }

    private void printInvalidName(InvalidName invalid) {

        if (!invalidHeaderPrinted) {

            messages.println(
                    "\n========== INVALID NAMES ==========\n");

            invalidHeaderPrinted = true;
        }

        messages.println(
                "Line " + invalid.getLineNumber()
                        + ": " + invalid.getName()
                        + " | " + invalid.getReason());
    }

    private void printSummary(
            long total,
            long valid,
            long invalid) {

        messages.println(
                "\n========== SUMMARY ==========");

        messages.println("Total input lines: " + total);
        messages.println("Valid names: " + valid);
        messages.println("Invalid names: " + invalid);
    }

    public static void main(String[] args) {

        if (args.length < 1 || args.length > 2) {

            System.err.println(
                    "Usage: name-sorter "
                            + "<input-file> [output-file]");

            System.exit(USAGE_ERROR);
        }

        String inputFile = args[0];

        String outputFile = args.length == 2
                ? args[1]
                : "sorted-names-list.txt";

        Path inputPath = Paths.get(inputFile)
                .toAbsolutePath()
                .normalize();

        Path outputPath = Paths.get(outputFile)
                .toAbsolutePath()
                .normalize();

        // Prevent overwriting the input file
        if (inputPath.equals(outputPath)) {

            System.err.println(
                    "Error: Input and output files must be different.");

            System.exit(USAGE_ERROR);
        }

        NameReader reader = new FileNameReader(inputFile);

        ExternalNameSorter sorter = new ExternalNameSorter();

        NameWriter writer = new CompositeNameWriter(
                Arrays.asList(
                        new ConsoleNameWriter(),
                        new FileNameWriter(outputFile)));

        NameSorterApp app = new NameSorterApp(
                reader,
                new NameParser(),
                sorter,
                writer);

        System.exit(app.run());
    }
}
