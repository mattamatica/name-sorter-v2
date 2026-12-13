package com.namesorter.writer;

import com.namesorter.model.PersonName;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleNameWriterTest {

    @Test
    void shouldPrintOnlyTheNamesOnePerLine() {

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
}
