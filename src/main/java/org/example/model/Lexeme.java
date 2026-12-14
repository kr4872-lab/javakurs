package org.example.model;

import java.util.List;
import java.util.stream.Collectors;

public class Lexeme implements TextPart {
    private final List<TextPart> parts;

    public Lexeme(List<TextPart> parts) {
        this.parts = List.copyOf(parts);
    }

    public List<TextPart> getParts() {
        return parts;
    }

    public int getWordCount() {
        return (int) parts.stream()
                .filter(part -> part instanceof Word)
                .count();
    }

    @Override
    public String toText() {
        return parts.stream()
                .map(TextPart::toText)
                .collect(Collectors.joining());
    }
}