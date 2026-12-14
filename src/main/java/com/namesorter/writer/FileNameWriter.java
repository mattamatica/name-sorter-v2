package com.namesorter.writer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import com.namesorter.model.PersonName;

/**
 * Writes names one per line to a file, in UTF-8, replacing the file if it exists.
 *
 * <p>The names are first written to a temporary file in the same directory, which is then moved
 * over the target. If the write fails, the target is left as it was, never half-written.
 */
public class FileNameWriter implements NameWriter {

    private final Path filePath;

    public FileNameWriter(String filePath) {

        this.filePath = Paths.get(filePath)
                .toAbsolutePath()
                .normalize();
    }

    @Override
    public Output open() throws IOException {

        if (Files.isDirectory(filePath)) {
            throw new IOException(filePath + " is a directory");
        }

        // Write through a symbolic link, as a plain write would, instead of replacing the link.
        Path target = Files.exists(filePath) ? filePath.toRealPath() : filePath;

        // A move is only atomic within one file system, so the temporary file goes next to
        // the target.
        Path temporary = target.resolveSibling(
                "." + target.getFileName() + "." + UUID.randomUUID() + ".tmp");

        return new FileOutput(
                Files.newBufferedWriter(temporary, StandardCharsets.UTF_8),
                temporary,
                target);
    }

    /** Writes to the temporary file. A commit moves it over the target; a close deletes it. */
    private static final class FileOutput implements Output {

        private final BufferedWriter out;
        private final Path temporary;
        private final Path target;

        FileOutput(BufferedWriter out, Path temporary, Path target) {

            this.out = out;
            this.temporary = temporary;
            this.target = target;
        }

        @Override
        public void write(PersonName name) throws IOException {

            out.write(name.getFullName());
            out.newLine();
        }

        @Override
        public void commit() throws IOException {

            out.close();

            moveOver(temporary, target);
        }

        @Override
        public void close() throws IOException {

            try {
                out.close();
            } finally {
                // Does nothing once the move has succeeded.
                Files.deleteIfExists(temporary);
            }
        }
    }

    private static void moveOver(Path source, Path target)
            throws IOException {

        try {

            Files.move(
                    source,
                    target,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);

        } catch (AtomicMoveNotSupportedException e) {

            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
