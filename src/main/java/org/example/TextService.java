package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Sentence;
import org.example.model.TextDocument;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TextService {
    private static final Logger LOG = LogManager.getLogger(TextService.class);

    private final TextParser parser = new TextParser();

    public List<Sentence> sortSentencesByWordCount(TextDocument document) {
        LOG.info("Сортировка предложений по возрастанию количества слов");
        return document.getAllSentences().stream()
                .sorted(Comparator.comparingInt(Sentence::getWordCount))
                .toList();
    }

    public List<Sentence> processFile(Path inputPath, Path outputPath) throws IOException {
        LOG.info("Чтение исходного текста из файла: {}", inputPath.toAbsolutePath());
        String rawText = Files.readString(inputPath, StandardCharsets.UTF_8);

        TextDocument document = parser.parse(rawText);
        List<Sentence> sortedSentences = sortSentencesByWordCount(document);

        String result = sortedSentences.stream()
                .map(Sentence::toText)
                .collect(Collectors.joining(System.lineSeparator()));

        Files.writeString(outputPath, result, StandardCharsets.UTF_8);
        LOG.info("Результат записан в файл: {} (предложений: {})", outputPath.toAbsolutePath(), sortedSentences.size());

        return sortedSentences;
    }
}