package org.example.model;

import java.util.List;
import java.util.stream.Collectors;

public class Sentence implements TextPart {
    private final List<Lexeme> lexemes;

    public Sentence(List<Lexeme> lexemes) {
        this.lexemes = List.copyOf(lexemes);
    }

    public List<Lexeme> getLexemes() {
        return lexemes;
    }

    public int getWordCount() {
        return lexemes.stream()
                .mapToInt(Lexeme::getWordCount)
                .sum();
    }

    @Override
    public String toText() {
        return lexemes.stream()
                .map(Lexeme::toText)
                .collect(Collectors.joining(" "));
    }
}