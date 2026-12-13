package com.namesorter.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Reads names from a UTF-8 text file, one name per line. Windows (CRLF) and Unix (LF) line endings
 * are both accepted, and a byte order mark at the start of the file is ignored.
 */
public class FileNameReader implements NameReader {

    private final Path filePath;

    public FileNameReader(String filePath) {

        this.filePath = Paths.get(filePath)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public LineSource open() throws IOException {

        if (!Files.exists(filePath)) {
            throw new FileNotFoundException(
                    "File not found: " + filePath);
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IOException(
                    "Input path is not a regular file: " + filePath);
        }

        return new Utf8LineSource(
                Files.newBufferedReader(filePath, StandardCharsets.UTF_8),
                filePath.toString(),
                true);
    }
}
