package com.namesorter.reader;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;

/**
 * Lines of UTF-8 text, with the rules every input follows: Windows (CRLF) and Unix (LF) line
 * endings are both accepted, a byte order mark at the start is ignored, and text that is not
 * UTF-8 is refused with a clear message.
 *
 * <p>The reader must report bad UTF-8, not replace it: use {@code Files.newBufferedReader}, or an
 * {@code InputStreamReader} given {@code StandardCharsets.UTF_8.newDecoder()}.
 */
final class Utf8LineSource implements LineSource {

    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private final BufferedReader in;
    private final String inputName;
    private final boolean closeInput;
    private boolean atStart = true;

    /**
     * @param inputName  names the input in error messages, such as a file path
     * @param closeInput whether {@link #close()} closes the reader; false for standard input,
     *                   which the program does not own
     */
    Utf8LineSource(BufferedReader in, String inputName, boolean closeInput) {
        this.in = in;
        this.inputName = inputName;
        this.closeInput = closeInput;
    }

    @Override
    public String readLine() throws IOException {

        String line;

        try {

            line = in.readLine();

        } catch (CharacterCodingException e) {

            // Without this, the message is only "Input length = 1".
            throw new IOException(
                    inputName + " is not UTF-8 text. Save it as UTF-8 and try again.",
                    e);
        }

        // Some Windows editors start a UTF-8 file with a byte order mark. Java reads it as part
        // of the first line, where it would become part of the first name.
        if (atStart && line != null && line.startsWith(BYTE_ORDER_MARK)) {
            line = line.substring(BYTE_ORDER_MARK.length());
        }

        atStart = false;

        return line;
    }

    @Override
    public void close() throws IOException {

        if (closeInput) {
            in.close();
        }
    }
}
