package com.namesorter.app;

import com.namesorter.model.PersonName;
import com.namesorter.reader.FileNameReader;
import com.namesorter.reader.LineSource;
import com.namesorter.reader.NameReader;
import com.namesorter.reader.StandardInputNameReader;
import com.namesorter.service.NameParser;
import com.namesorter.service.ExternalNameSorter;
import com.namesorter.service.LocaleNameOrder;
import com.namesorter.service.NameOrder;
import com.namesorter.service.SortedNames;
import com.namesorter.service.StreamSorter;
import com.namesorter.writer.NameWriter;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameSorterAppTest {

    private final ByteArrayOutputStream messages = new ByteArrayOutputStream();

    private final List<String> written = new ArrayList<>();

    private final NameWriter recordingWriter = () -> name -> written.add(name.getFullName());

    @Test
    void shouldWriteSortedNamesAndReturnSuccess() {

        int exitCode = app(lines("Leo Gardner", "Marin Alvarez")).run();

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
        assertTrue(messages().contains("Valid names: 2"), messages());
    }

    @Test
    void shouldReportInvalidLinesAndStillSortTheRest() {

        int exitCode = app(lines("Leo Gardner", "Cher", "Marin Alvarez")).run();

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
        assertTrue(messages().contains("Line 2: Cher"), messages());
    }

    @Test
    void shouldReturnFileErrorWhenTheInputCannotBeRead() {

        NameReader failingReader = () -> {
            throw new IOException("File not found: names.txt");
        };

        int exitCode = app(failingReader).run();

        assertEquals(NameSorterApp.FILE_ERROR, exitCode);
        assertTrue(written.isEmpty());
        assertTrue(messages().contains("File not found: names.txt"), messages());
    }

    @Test
    void shouldReturnFileErrorWhenTheOutputCannotBeWritten() {

        NameWriter failingWriter = () -> {
            throw new IOException("Disk full");
        };

        NameSorterApp app = new NameSorterApp(
                lines("Leo Gardner"),
                new NameParser(),
                new ExternalNameSorter(),
                failingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.FILE_ERROR, app.run());
        assertTrue(messages().contains("Disk full"), messages());
    }

    @Test
    void shouldSortAListLargerThanOneChunkUsingTemporaryFiles(@TempDir Path temporary)
            throws IOException {

        // Chunks of 2 names, so 5 names make 3 runs, and at most 2 runs are merged at once.
        ExternalNameSorter smallChunks = new ExternalNameSorter(new NameOrder(), 2, 2, temporary);

        NameSorterApp app = new NameSorterApp(
                lines("Leo Gardner", "Cher", "Marin Alvarez", "Janet Parsons",
                        "Adonis Julius Archer", "Vaughn Lewis"),
                new NameParser(),
                smallChunks,
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, app.run());

        assertEquals(
                List.of("Marin Alvarez", "Adonis Julius Archer", "Leo Gardner", "Vaughn Lewis",
                        "Janet Parsons"),
                written);

        assertTrue(messages().contains("Line 2: Cher"), messages());
        assertTrue(messages().contains("Valid names: 5"), messages());

        try (Stream<Path> left = Files.list(temporary)) {
            assertEquals(0, left.count(), "temporary files were not deleted");
        }
    }

    @Test
    void shouldReadTheFilesWithoutALocale() {

        NameSorterApp.Arguments arguments = NameSorterApp.parseArguments(new String[] {"in.txt"});

        assertEquals("in.txt", arguments.inputFile());
        assertEquals("sorted-names-list.txt", arguments.outputFile());
        assertNull(arguments.locale());
    }

    @Test
    void shouldReadALocaleInEitherFormAndInAnyPlace() {

        NameSorterApp.Arguments separate =
                NameSorterApp.parseArguments(new String[] {"--locale", "sv", "in.txt", "out.txt"});

        NameSorterApp.Arguments joined =
                NameSorterApp.parseArguments(new String[] {"in.txt", "--locale=de-CH"});

        NameSorterApp.Arguments withDash =
                NameSorterApp.parseArguments(new String[] {"-", "out.txt", "--locale", "sv"});

        assertEquals(Locale.forLanguageTag("sv"), separate.locale());
        assertEquals("out.txt", separate.outputFile());
        assertEquals(Locale.forLanguageTag("de-CH"), joined.locale());
        assertEquals("-", withDash.inputFile());
        assertEquals("out.txt", withDash.outputFile());
    }

    @Test
    void shouldRefuseWrongArguments() {

        assertUsageError("Expected an input file and at most one output file");
        assertUsageError("Expected an input file and at most one output file", "a.txt", "b.txt", "c.txt");
        assertUsageError("--locale needs a language, such as sv", "in.txt", "--locale");
        assertUsageError("--locale is given more than once", "--locale", "sv", "--locale=de", "in.txt");
        assertUsageError("Unknown option: --reverse", "--reverse", "in.txt");
    }

    @Test
    void shouldRefuseALocaleThatCannotBeUsed() {

        assertUsageError(
                "Not a language tag: \"sv_SE\". Use a tag such as en, sv or de-CH.",
                "--locale", "sv_SE", "in.txt");

        assertUsageError(
                "No sort rules for the language \"xx\"",
                "--locale=xx", "in.txt");
    }

    @Test
    void shouldSortWithTheRulesOfTheLocale() {

        written.clear();

        NameSorterApp swedish = new NameSorterApp(
                lines("Sven Åberg", "Lars Zetterberg", "Anna Berg"),
                new NameParser(),
                new ExternalNameSorter(new LocaleNameOrder(Locale.forLanguageTag("sv"))),
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, swedish.run());
        assertEquals(List.of("Anna Berg", "Lars Zetterberg", "Sven Åberg"), written);
    }

    private static void assertUsageError(String message, String... args) {

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> NameSorterApp.parseArguments(args));

        assertEquals(message, e.getMessage());
    }

    @Test
    void shouldReadStandardInputForADash() {

        assertTrue(NameSorterApp.readerFor("-") instanceof StandardInputNameReader);
        assertTrue(NameSorterApp.readerFor("names.txt") instanceof FileNameReader);
    }

    @Test
    void shouldSortNamesFromStandardInput() {

        NameReader standardInput = new StandardInputNameReader(new ByteArrayInputStream(
                "Leo Gardner\nMarin Alvarez\n".getBytes(StandardCharsets.UTF_8)));

        assertEquals(NameSorterApp.SUCCESS, app(standardInput).run());
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), written);
    }

    @Test
    void shouldRefuseToOverwriteTheInputFile() {

        assertTrue(NameSorterApp.isSameFile("names.txt", "./names.txt"));
        assertFalse(NameSorterApp.isSameFile("names.txt", "sorted-names-list.txt"));
    }

    @Test
    void shouldRefuseAnOutputFileThatIsASymbolicLinkToTheInput(@TempDir Path folder) throws IOException {

        Path input = Files.writeString(folder.resolve("real.txt"), "Cher\n");
        Path link;

        try {
            link = Files.createSymbolicLink(folder.resolve("link.txt"), input.getFileName());
        } catch (IOException | UnsupportedOperationException e) {
            Assumptions.assumeTrue(false, "This system cannot make symbolic links: " + e);
            return;
        }

        assertTrue(NameSorterApp.isSameFile(input.toString(), link.toString()));
    }

    @Test
    void shouldRefuseAnOutputFileThatIsAHardLinkToTheInput(@TempDir Path folder) throws IOException {

        Path input = Files.writeString(folder.resolve("real.txt"), "Cher\n");
        Path link = Files.createLink(folder.resolve("other.txt"), input);

        assertTrue(NameSorterApp.isSameFile(input.toString(), link.toString()));
    }

    @Test
    void shouldRefuseTheInputNamedInAnotherCaseWhenTheFileSystemIgnoresCase(@TempDir Path folder)
            throws IOException {

        Path input = Files.writeString(folder.resolve("Upper.txt"), "Cher\n");
        Path otherCase = folder.resolve("upper.txt");

        // On a file system that respects case, upper.txt is a different file, which does not exist.
        assertEquals(Files.exists(otherCase), NameSorterApp.isSameFile(input.toString(), otherCase.toString()));
    }

    @Test
    void shouldAllowADifferentExistingFile(@TempDir Path folder) throws IOException {

        Path input = Files.writeString(folder.resolve("names.txt"), "Cher\n");
        Path output = Files.writeString(folder.resolve("sorted.txt"), "");

        assertFalse(NameSorterApp.isSameFile(input.toString(), output.toString()));
    }

    @Test
    void shouldSortAFileThroughRunAsMainWould(@TempDir Path folder) throws IOException {

        Path input = Files.writeString(folder.resolve("names.txt"), "Leo Gardner\nCher\nMarin Alvarez\n");
        Path output = folder.resolve("sorted.txt");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream messages = new ByteArrayOutputStream();

        int exitCode = NameSorterApp.run(
                new String[] {input.toString(), output.toString()},
                InputStream.nullInputStream(),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), Files.readAllLines(output));
        assertEquals("Marin Alvarez\nLeo Gardner\n", out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
        assertTrue(messages.toString(StandardCharsets.UTF_8).contains("Line 2: Cher"));
    }

    @Test
    void shouldReadStandardInputThroughRun(@TempDir Path folder) throws IOException {

        Path output = folder.resolve("sorted.txt");

        int exitCode = NameSorterApp.run(
                new String[] {"-", output.toString()},
                new ByteArrayInputStream("Leo Gardner\nMarin Alvarez\n".getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, exitCode);
        assertEquals(List.of("Marin Alvarez", "Leo Gardner"), Files.readAllLines(output));
    }

    @Test
    void shouldReturnAUsageErrorFromRunForBadArguments() {

        ByteArrayOutputStream messages = new ByteArrayOutputStream();

        int exitCode = NameSorterApp.run(
                new String[0],
                InputStream.nullInputStream(),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.USAGE_ERROR, exitCode);
        assertTrue(messages.toString(StandardCharsets.UTF_8).contains("Usage: name-sorter"));
    }

    @Test
    void shouldLeaveTheInputAloneWhenRunIsGivenALinkToIt(@TempDir Path folder) throws IOException {

        Path input = Files.writeString(folder.resolve("real.txt"), "Zed Adams\nCher\n");
        Path link = Files.createLink(folder.resolve("other.txt"), input);
        ByteArrayOutputStream messages = new ByteArrayOutputStream();

        int exitCode = NameSorterApp.run(
                new String[] {input.toString(), link.toString()},
                InputStream.nullInputStream(),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8),
                new PrintStream(messages, true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.USAGE_ERROR, exitCode);
        assertEquals(List.of("Zed Adams", "Cher"), Files.readAllLines(input));
        assertTrue(messages.toString(StandardCharsets.UTF_8).contains("must be different"));
    }

    @Test
    void shouldAcceptAnySorterThatImplementsTheInterface() {

        // A sorter that gives the names in reverse input order, so the app's result can only
        // come from this sorter.
        StreamSorter reversing = names -> {
            List<PersonName> all = new ArrayList<>();
            for (PersonName name; (name = names.next()) != null; ) {
                all.add(0, name);
            }
            return SortedNames.of(all);
        };

        List<String> written = new ArrayList<>();
        NameSorterApp app = new NameSorterApp(
                lines("Marin Alvarez", "Leo Gardner"),
                new NameParser(),
                reversing,
                () -> name -> written.add(name.getFullName()),
                new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));

        assertEquals(NameSorterApp.SUCCESS, app.run());
        assertEquals(List.of("Leo Gardner", "Marin Alvarez"), written);
    }

    @Test
    void shouldAllowAnyOutputFileForStandardInput() {

        // A file named "-" is not the input when the input is standard input.
        assertFalse(NameSorterApp.isSameFile("-", "-"));
    }

    private static NameReader lines(String... lines) {
        return () -> LineSource.of(List.of(lines));
    }

    private NameSorterApp app(NameReader reader) {

        return new NameSorterApp(
                reader,
                new NameParser(),
                new ExternalNameSorter(),
                recordingWriter,
                new PrintStream(messages, true, StandardCharsets.UTF_8));
    }

    private String messages() {
        return messages.toString(StandardCharsets.UTF_8);
    }
}
