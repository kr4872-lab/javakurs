package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Lexeme;
import org.example.model.Paragraph;
import org.example.model.Punctuation;
import org.example.model.Sentence;
import org.example.model.Symbol;
import org.example.model.TextDocument;
import org.example.model.TextPart;
import org.example.model.Word;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextParser {
    private static final Logger LOG = LogManager.getLogger(TextParser.class);

    private static final Pattern PARAGRAPH_SPLIT = Pattern.compile("\\R+");
    private static final Pattern WHITESPACE_SEQ = Pattern.compile("[ \\t]+");
    private static final Pattern SENTENCE_SPLIT = Pattern.compile("(?<=[.!?…])\\s+");
    private static final Pattern LEXEME_PART = Pattern.compile("([\\p{L}\\p{N}_]+(?:-[\\p{L}\\p{N}_]+)*)|([^\\p{L}\\p{N}_]+)");

    public TextDocument parse(String rawText) {
        LOG.info("Начало разбора текста, длина: {} символов", rawText == null ? 0 : rawText.length());
        if (rawText == null || rawText.isBlank()) {
            return new TextDocument(List.of());
        }

        List<Paragraph> paragraphs = new ArrayList<>();
        for (String rawParagraph : PARAGRAPH_SPLIT.split(rawText)) {
            String normalized = WHITESPACE_SEQ.matcher(rawParagraph.trim()).replaceAll(" ");
            if (!normalized.isEmpty()) {
                paragraphs.add(parseParagraph(normalized));
            }
        }

        LOG.info("Разбор завершён: абзацев — {}", paragraphs.size());
        return new TextDocument(paragraphs);
    }

    private Paragraph parseParagraph(String normalizedParagraph) {
        List<Sentence> sentences = new ArrayList<>();
        for (String rawSentence : SENTENCE_SPLIT.split(normalizedParagraph)) {
            String trimmed = rawSentence.trim();
            if (!trimmed.isEmpty()) {
                sentences.add(parseSentence(trimmed));
            }
        }
        return new Paragraph(sentences);
    }

    private Sentence parseSentence(String sentenceText) {
        List<Lexeme> lexemes = new ArrayList<>();
        for (String token : sentenceText.split(" ")) {
            if (!token.isEmpty()) {
                lexemes.add(parseLexeme(token));
            }
        }
        return new Sentence(lexemes);
    }

    private Lexeme parseLexeme(String token) {
        List<TextPart> parts = new ArrayList<>();
        Matcher matcher = LEXEME_PART.matcher(token);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                parts.add(new Word(toSymbols(matcher.group(1))));
            } else if (matcher.group(2) != null) {
                parts.add(new Punctuation(toSymbols(matcher.group(2))));
            }
        }
        return new Lexeme(parts);
    }

    private List<Symbol> toSymbols(String text) {
        List<Symbol> symbols = new ArrayList<>(text.length());
        for (int i = 0; i < text.length(); i++) {
            symbols.add(new Symbol(text.charAt(i)));
        }
        return symbols;
    }
}