package com.namesorter.model;

/** A line that is not a valid name, with its 1-based line number and the reason. */
public class InvalidName {

    private final long lineNumber;
    private final String name;
    private final String reason;

    public InvalidName(
            long lineNumber,
            String name,
            String reason) {
        this.lineNumber = lineNumber;
        this.name = name;
        this.reason = reason;
    }

    public long getLineNumber() {
        return lineNumber;
    }

    public String getName() {
        return name;
    }

    public String getReason() {
        return reason;
    }
}
