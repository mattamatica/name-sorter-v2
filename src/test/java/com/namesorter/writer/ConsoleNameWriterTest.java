package com.namesorter.writer;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsoleNameWriterTest {

    @Test
    void shouldPrintOnlyTheNamesOnePerLine() throws IOException {

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        ConsoleNameWriter writer = new ConsoleNameWriter(
                new PrintStream(buffer, true, StandardCharsets.UTF_8));

        writer.write(List.of(
                new PersonName("Marin Alvarez"),
                new PersonName("José García")));

        assertEquals(
                List.of("Marin Alvarez", "José García"),
                buffer.toString(StandardCharsets.UTF_8).lines().toList());
    }

    @Test
    void shouldReportAFailedWrite() {

        OutputStream full = new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                throw new IOException("No space left on device");
            }
        };

        ConsoleNameWriter writer = new ConsoleNameWriter(
                new PrintStream(full, true, StandardCharsets.UTF_8));

        assertThrows(
                IOException.class,
                () -> writer.write(List.of(new PersonName("Marin Alvarez"))));
    }
}
