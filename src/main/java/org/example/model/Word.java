package org.example.model;

import java.util.List;
import java.util.stream.Collectors;

public class Word implements TextPart {
    private final List<Symbol> symbols;

    public Word(List<Symbol> symbols) {
        this.symbols = List.copyOf(symbols);
    }

    public List<Symbol> getSymbols() {
        return symbols;
    }

    @Override
    public String toText() {
        return symbols.stream()
                .map(Symbol::toText)
                .collect(Collectors.joining());
    }
}