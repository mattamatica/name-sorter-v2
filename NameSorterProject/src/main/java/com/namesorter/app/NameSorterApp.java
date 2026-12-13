package com.namesorter.app;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.namesorter.model.InvalidName;
import com.namesorter.model.PersonName;

import com.namesorter.reader.NameReader;
import com.namesorter.reader.FileNameReader;

import com.namesorter.service.NameSorter;

import com.namesorter.writer.NameWriter;
import com.namesorter.writer.ConsoleNameWriter;
import com.namesorter.writer.FileNameWriter;
import com.namesorter.writer.CompositeNameWriter;

public class NameSorterApp {

        private final NameReader reader;
        private final NameSorter sorter;
        private final NameWriter writer;

        public NameSorterApp(
                        NameReader reader,
                        NameSorter sorter,
                        NameWriter writer) {

                this.reader = reader;
                this.sorter = sorter;
                this.writer = writer;
        }

        public void run() {

                try {

                        // Step 1: Read names
                        List<String> rawNames = reader.readNames();

                        List<PersonName> validNames = new ArrayList<>();

                        List<InvalidName> invalidNames = new ArrayList<>();

                        // Step 2: Validate names
                        for (int i = 0; i < rawNames.size(); i++) {

                                String name = rawNames.get(i).trim();

                                if (name.isEmpty()) {
                                        continue;
                                }

                                try {

                                        validNames.add(
                                                        new PersonName(name));

                                } catch (IllegalArgumentException e) {

                                        invalidNames.add(
                                                        new InvalidName(
                                                                        i + 1,
                                                                        name,
                                                                        e.getMessage()));
                                }
                        }

                        // Step 3: Sort names
                        List<PersonName> sortedNames = sorter.sort(validNames);

                        // Step 4: Write results
                        writer.write(sortedNames);

                        // Step 5: Report invalid names
                        printInvalidNames(invalidNames);

                        // Step 6: Display summary
                        printSummary(
                                        rawNames.size(),
                                        validNames.size(),
                                        invalidNames.size());

                } catch (IOException e) {

                        System.err.println(
                                        "File error: " + e.getMessage());
                }
        }

        private void printInvalidNames(
                        List<InvalidName> invalidNames) {

                if (invalidNames.isEmpty()) {
                        return;
                }

                System.err.println(
                                "\n========== INVALID NAMES ==========\n");

                for (InvalidName invalid : invalidNames) {

                        System.err.println(
                                        "Line " + invalid.getLineNumber()
                                                        + ": " + invalid.getName()
                                                        + " | " + invalid.getReason());
                }
        }

        private void printSummary(
                        int total,
                        int valid,
                        int invalid) {

                System.out.println(
                                "\n========== SUMMARY ==========");

                System.out.println("Total input lines: " + total);
                System.out.println("Valid names: " + valid);
                System.out.println("Invalid names: " + invalid);
        }

        public static void main(String[] args) {

                if (args.length < 1 || args.length > 2) {

                        System.out.println(
                                        "Usage: java NameSorterApp "
                                                        + "<input-file> [output-file]");

                        System.exit(1);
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

                        System.exit(1);
                }

                NameReader reader = new FileNameReader(inputFile);

                NameSorter sorter = new NameSorter();

                NameWriter writer = new CompositeNameWriter(
                                Arrays.asList(
                                                new ConsoleNameWriter(),
                                                new FileNameWriter(outputFile)));

                NameSorterApp app = new NameSorterApp(
                                reader,
                                sorter,
                                writer);

                app.run();
        }
}
