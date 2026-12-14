package com.namesorter.model;

/**
 * Thrown when text is not a valid name, for example "Cher" with no given name. The message says
 * why.
 *
 * <p>It is a separate type so that the parser can report invalid input lines without also
 * catching the {@link IllegalArgumentException} of a programming error.
 */
public class InvalidNameException extends IllegalArgumentException {

    public InvalidNameException(String reason) {
        super(reason);
    }
}
