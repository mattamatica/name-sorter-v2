package com.namesorter.model;

public class InvalidName {

    private final int lineNumber;
    private final String name;
    private final String reason;

    public InvalidName(
            int lineNumber,
            String name,
            String reason) {
        this.lineNumber = lineNumber;
        this.name = name;
        this.reason = reason;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getName() {
        return name;
    }

    public String getReason() {
        return reason;
    }
}
