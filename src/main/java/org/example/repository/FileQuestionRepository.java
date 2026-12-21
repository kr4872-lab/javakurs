package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.QuizException;
import org.example.model.MultipleChoiceQuestion;
import org.example.model.Question;
import org.example.model.TextQuestion;
import org.example.model.TrueFalseQuestion;
import org.example.service.QuestionFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FileQuestionRepository implements QuestionRepository {
    private static final Logger LOG = LogManager.getLogger(FileQuestionRepository.class);

    private final Path filePath;

    public FileQuestionRepository(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Question> loadAll() throws IOException {
        if (!Files.exists(filePath)) {
            LOG.warn("Файл {} не найден, создаётся банк вопросов по умолчанию", filePath.toAbsolutePath());
            List<Question> defaults = createDefaultQuestions();
            saveAll(defaults);
            return new ArrayList<>(defaults);
        }

        List<Question> questions = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    Question question = QuestionFactory.fromLine(trimmed);
                    questions.add(question);
                    LOG.debug("Загружен вопрос (строка {}): type={}", lineNumber, question.getType());
                } catch (QuizException e) {
                    LOG.warn("Пропущена некорректная строка {} в {}: {}", lineNumber, filePath, e.getMessage());
                }
            }
        }

        LOG.info("Из файла {} загружено вопросов: {}", filePath.toAbsolutePath(), questions.size());
        return questions;
    }

    @Override
    public void saveAll(List<Question> questions) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String content = questions.stream()
                .map(Question::toFileLine)
                .collect(Collectors.joining(System.lineSeparator()));
        Files.writeString(filePath, content, StandardCharsets.UTF_8);
        LOG.info("В файл {} сохранено вопросов: {}", filePath.toAbsolutePath(), questions.size());
    }

    private List<Question> createDefaultQuestions() {
        return List.of(
                new TextQuestion("Столица Беларуси?", "Минск"),
                new TextQuestion("Какой метод является точкой входа в программу на Java?", "main"),
                new TextQuestion("Какое ключевое слово используется для наследования класса в Java?", "extends"),
                new TextQuestion("Какое ключевое слово запрещает изменение переменной?", "final"),
                new TextQuestion("Какой пакет содержит классы ArrayList и HashMap?", "java.util"),
                new MultipleChoiceQuestion(
                        "Какой паттерн GoF позволяет подменять алгоритм во время выполнения?",
                        "Strategy",
                        List.of("Singleton", "Strategy", "Decorator", "Adapter")
                ),
                new TrueFalseQuestion("В Java объект String является неизменяемым (immutable)?", "true")
        );
    }
}