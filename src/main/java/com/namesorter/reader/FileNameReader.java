package com.namesorter.reader;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Reads names from a UTF-8 text file, one name per line. Windows (CRLF) and Unix (LF) line endings
 * are both accepted, and a byte order mark at the start of the file is ignored.
 */
public class FileNameReader implements NameReader {

    private static final String BYTE_ORDER_MARK = "\uFEFF";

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

        return new FileLineSource(
                filePath,
                Files.newBufferedReader(filePath, StandardCharsets.UTF_8));
    }

    private static final class FileLineSource implements LineSource {

        private final Path filePath;
        private final BufferedReader in;
        private boolean atStart = true;

        FileLineSource(Path filePath, BufferedReader in) {
            this.filePath = filePath;
            this.in = in;
        }

        @Override
        public String readLine() throws IOException {

            String line;

            try {

                line = in.readLine();

            } catch (CharacterCodingException e) {

                // Without this, the message is only "Input length = 1".
                throw new IOException(
                        filePath + " is not UTF-8 text. Save it as UTF-8 and try again.",
                        e);
            }

            // Some Windows editors start a UTF-8 file with a byte order mark. Java reads it as
            // part of the first line, where it would become part of the first name.
            if (atStart && line != null && line.startsWith(BYTE_ORDER_MARK)) {
                line = line.substring(BYTE_ORDER_MARK.length());
            }

            atStart = false;

            return line;
        }

        @Override
        public void close() throws IOException {
            in.close();
        }
    }
}
