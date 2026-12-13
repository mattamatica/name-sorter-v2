package com.namesorter.model;

import java.util.regex.Pattern;

/**
 * Whitespace as Unicode defines it, not only ASCII.
 *
 * <p>{@link String#trim()}, {@link String#strip()} and the regex {@code \s} all miss the no-break
 * space (U+00A0), which is common in text copied from word processors and web pages. Without
 * this class, {@code "Anna\u00A0Smith"} would be read as one word.
 */
public final class Whitespace {

    private static final Pattern RUN =
            Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    private static final Pattern AT_ENDS =
            Pattern.compile("^\\s+|\\s+$", Pattern.UNICODE_CHARACTER_CLASS);

    private Whitespace() {
    }

    /** Removes whitespace from the start and end of the text. */
    public static String strip(String text) {
        return AT_ENDS.matcher(text).replaceAll("");
    }

    /** Splits text that has no whitespace at its ends into words. */
    public static String[] words(String strippedText) {
        return RUN.split(strippedText);
    }
}
