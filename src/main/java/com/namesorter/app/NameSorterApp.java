package com.namesorter.app;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.namesorter.model.InvalidName;

import com.namesorter.reader.LineSource;
import com.namesorter.reader.NameReader;
import com.namesorter.reader.FileNameReader;
import com.namesorter.reader.StandardInputNameReader;

import com.namesorter.service.NameParser;
import com.namesorter.service.ExternalNameSorter;
import com.namesorter.service.LocaleNameOrder;
import com.namesorter.service.NameOrder;
import com.namesorter.service.ParsedNames;
import com.namesorter.service.SortedNames;
import com.namesorter.service.StreamSorter;

import com.namesorter.writer.NameWriter;
import com.namesorter.writer.ConsoleNameWriter;
import com.namesorter.writer.FileNameWriter;
import com.namesorter.writer.CompositeNameWriter;

/**
 * Command-line entry point: {@code name-sorter <input-file> [output-file]}. An input file of
 * {@code -} reads standard input.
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
    private final StreamSorter sorter;
    private final NameWriter writer;
    private final PrintStream messages;

    private boolean invalidHeaderPrinted;

    public NameSorterApp(
            NameReader reader,
            NameParser parser,
            StreamSorter sorter,
            NameWriter writer) {

        this(reader, parser, sorter, writer, System.err);
    }

    /** @param messages where to report invalid lines, the summary and errors */
    public NameSorterApp(
            NameReader reader,
            NameParser parser,
            StreamSorter sorter,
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
                "Line " + invalid.lineNumber()
                        + ": " + invalid.name()
                        + " | " + invalid.reason());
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

    /** As an input file, means "read standard input", as in {@code cat names.txt | name-sorter -}. */
    static final String STANDARD_INPUT = "-";

    static final String USAGE =
            "Usage: name-sorter [--locale <language>] <input-file> [output-file]\n"
                    + "Give - as the input file to read standard input.\n"
                    + "--locale sorts with the alphabet of a language, for example --locale sv"
                    + " for Swedish.";

    private static final String LOCALE_OPTION = "--locale";

    /** The command line, checked. {@code locale} is {@code null} for the default order. */
    record Arguments(String inputFile, String outputFile, Locale locale) {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.in, System.out, System.err));
    }

    /**
     * Runs the program as {@code main} does, with the given streams, and returns the exit code
     * instead of ending the JVM.
     *
     * @param in       standard input, read when the input file is {@code -}
     * @param out      where the sorted names are printed
     * @param messages where invalid lines, the summary and errors are printed
     */
    static int run(String[] args, InputStream in, PrintStream out, PrintStream messages) {

        Arguments arguments;

        try {

            arguments = parseArguments(args);

        } catch (IllegalArgumentException e) {

            messages.println("Error: " + e.getMessage() + "\n" + USAGE);

            return USAGE_ERROR;
        }

        if (isSameFile(arguments.inputFile(), arguments.outputFile())) {

            messages.println(
                    "Error: Input and output files must be different.");

            return USAGE_ERROR;
        }

        StreamSorter sorter = new ExternalNameSorter(
                arguments.locale() == null
                        ? new NameOrder()
                        : new LocaleNameOrder(arguments.locale()));

        NameWriter writer = new CompositeNameWriter(
                List.of(
                        new ConsoleNameWriter(out),
                        new FileNameWriter(arguments.outputFile())));

        NameSorterApp app = new NameSorterApp(
                readerFor(arguments.inputFile(), in),
                new NameParser(),
                sorter,
                writer,
                messages);

        return app.run();
    }

    /**
     * Reads {@code [--locale <language>] <input-file> [output-file]}. The option can also be
     * written {@code --locale=<language>}, and can come anywhere. A file whose name starts with
     * {@code --} is given as {@code ./--name}.
     *
     * @throws IllegalArgumentException with a message for the user, if the arguments are wrong
     */
    static Arguments parseArguments(String[] args) {

        List<String> files = new ArrayList<>();
        String languageTag = null;

        for (int i = 0; i < args.length; i++) {

            String arg = args[i];
            String tag;

            if (arg.equals(LOCALE_OPTION)) {

                if (i + 1 == args.length) {
                    throw new IllegalArgumentException(LOCALE_OPTION + " needs a language, such as sv");
                }

                tag = args[++i];

            } else if (arg.startsWith(LOCALE_OPTION + "=")) {

                tag = arg.substring(LOCALE_OPTION.length() + 1);

            } else if (arg.startsWith("--")) {

                throw new IllegalArgumentException("Unknown option: " + arg);

            } else {

                files.add(arg);
                continue;
            }

            if (languageTag != null) {
                throw new IllegalArgumentException(LOCALE_OPTION + " is given more than once");
            }

            languageTag = tag;
        }

        if (files.isEmpty() || files.size() > 2) {
            throw new IllegalArgumentException("Expected an input file and at most one output file");
        }

        return new Arguments(
                files.get(0),
                files.size() == 2 ? files.get(1) : "sorted-names-list.txt",
                languageTag == null ? null : localeFor(languageTag));
    }

    /** The locale for a language tag such as {@code sv} or {@code de-CH}, if Java can sort it. */
    static Locale localeFor(String languageTag) {

        Locale locale = Locale.forLanguageTag(languageTag);

        if (locale.getLanguage().isEmpty()) {
            throw new IllegalArgumentException(
                    "Not a language tag: \"" + languageTag + "\". Use a tag such as en, sv or de-CH.");
        }

        if (!LocaleNameOrder.hasRulesFor(locale)) {
            throw new IllegalArgumentException(
                    "No sort rules for the language \"" + languageTag + "\"");
        }

        return locale;
    }

    /** Standard input for {@value #STANDARD_INPUT}, otherwise the named file. */
    static NameReader readerFor(String inputFile) {
        return readerFor(inputFile, System.in);
    }

    static NameReader readerFor(String inputFile, InputStream in) {

        return STANDARD_INPUT.equals(inputFile)
                ? new StandardInputNameReader(in)
                : new FileNameReader(inputFile);
    }

    /** Whether writing the output would overwrite the input. Never true for standard input. */
    static boolean isSameFile(String inputFile, String outputFile) {

        if (STANDARD_INPUT.equals(inputFile)) {
            return false;
        }

        Path inputPath = Paths.get(inputFile)
                .toAbsolutePath()
                .normalize();

        Path outputPath = Paths.get(outputFile)
                .toAbsolutePath()
                .normalize();

        if (inputPath.equals(outputPath)) {
            return true;
        }

        // Different paths can still name one file: a symbolic link, a hard link, or a name in
        // another case on a file system that ignores case (macOS and Windows by default).
        if (Files.exists(inputPath) && Files.exists(outputPath)) {

            try {
                return Files.isSameFile(inputPath, outputPath);
            } catch (IOException e) {
                // Not known to be the same file: reading or writing will report any problem.
                return false;
            }
        }

        return false;
    }
}
