package org.example.model;

import java.util.List;
import java.util.stream.Collectors;

public class Paragraph implements TextPart {
    private final List<Sentence> sentences;

    public Paragraph(List<Sentence> sentences) {
        this.sentences = List.copyOf(sentences);
    }

    public List<Sentence> getSentences() {
        return sentences;
    }

    @Override
    public String toText() {
        return sentences.stream()
                .map(Sentence::toText)
                .collect(Collectors.joining(" "));
    }
}