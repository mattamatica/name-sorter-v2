package com.namesorter.writer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Collectors;
import com.namesorter.model.PersonName;

public class FileNameWriter implements NameWriter {

        private final Path filePath;

        public FileNameWriter(String filePath) {

                this.filePath = Paths.get(filePath)
                                .toAbsolutePath()
                                .normalize();
        }

        @Override
        public void write(List<PersonName> names)
                        throws IOException {

                List<String> lines = names.stream()
                                .map(PersonName::getFullName)
                                .collect(Collectors.toList());

                Files.write(
                                filePath,
                                lines,
                                StandardCharsets.UTF_8,
                                StandardOpenOption.CREATE,
                                StandardOpenOption.TRUNCATE_EXISTING);

                System.out.println(
                                "\nSorted names saved to: " + filePath);
        }
}
