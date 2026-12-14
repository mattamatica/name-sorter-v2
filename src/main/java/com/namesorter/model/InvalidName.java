package com.namesorter.model;

/** A line that is not a valid name, with its 1-based line number and the reason. */
public record InvalidName(long lineNumber, String name, String reason) {
}
