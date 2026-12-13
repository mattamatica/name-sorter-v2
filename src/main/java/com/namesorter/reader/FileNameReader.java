package com.namesorter.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Reads names from a UTF-8 text file, one name per line. Windows (CRLF) and Unix (LF) line endings
 * are both accepted, and a byte order mark at the start of the file is ignored.
 */
public class FileNameReader implements NameReader {

    private static final String BYTE_ORDER_MARK = "﻿";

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

        List<String> lines;

        try {

            lines = Files.readAllLines(
                    filePath,
                    StandardCharsets.UTF_8);

        } catch (CharacterCodingException e) {

            // Without this, the message is only "Input length = 1".
            throw new IOException(
                    filePath + " is not UTF-8 text. Save it as UTF-8 and try again.",
                    e);
        }

        removeByteOrderMark(lines);

        return lines;
    }

    // Some Windows editors start a UTF-8 file with a byte order mark. Java reads it as part of the
    // first line, where it would become part of the first name.
    private static void removeByteOrderMark(List<String> lines) {

        if (!lines.isEmpty() && lines.get(0).startsWith(BYTE_ORDER_MARK)) {
            lines.set(0, lines.get(0).substring(BYTE_ORDER_MARK.length()));
        }
    }
}
