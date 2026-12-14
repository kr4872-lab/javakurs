package org.example.model;

import java.util.List;
import java.util.stream.Collectors;

public class TextDocument implements TextPart {
    private final List<Paragraph> paragraphs;

    public TextDocument(List<Paragraph> paragraphs) {
        this.paragraphs = List.copyOf(paragraphs);
    }

    public List<Paragraph> getParagraphs() {
        return paragraphs;
    }

    public List<Sentence> getAllSentences() {
        return paragraphs.stream()
                .flatMap(paragraph -> paragraph.getSentences().stream())
                .toList();
    }

    @Override
    public String toText() {
        return paragraphs.stream()
                .map(Paragraph::toText)
                .collect(Collectors.joining(System.lineSeparator()));
    }
}