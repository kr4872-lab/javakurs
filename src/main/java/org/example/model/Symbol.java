package org.example.model;

public class Symbol implements TextPart {
    private final char value;

    public Symbol(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    @Override
    public String toText() {
        return String.valueOf(value);
    }
}