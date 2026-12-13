package com.namesorter.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileNameReader implements NameReader {

    private final Path filePath;

    public FileNameReader(String filePath) {

        this.filePath = Paths.get(filePath)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public List<String> readNames() throws IOException {

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException(
                    "File not found: " + filePath);
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IOException(
                    "Input path is not a regular file: " + filePath);
        }

        return Files.readAllLines(
                filePath,
                StandardCharsets.UTF_8);
    }
}
