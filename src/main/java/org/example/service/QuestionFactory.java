package org.example.service;

import org.example.exception.QuizException;
import org.example.model.MultipleChoiceQuestion;
import org.example.model.Question;
import org.example.model.QuestionType;
import org.example.model.TextQuestion;
import org.example.model.TrueFalseQuestion;

import java.util.Arrays;
import java.util.List;

public final class QuestionFactory {

    private QuestionFactory() {
    }

    public static Question fromLine(String line) throws QuizException {
        if (line == null || line.isBlank()) {
            throw new QuizException("Пустая строка вопроса");
        }

        String[] parts = line.split("\\|", -1);
        String tag = parts[0].trim().toUpperCase();

        return switch (tag) {
            case "CHOICE" -> {
                if (parts.length != 4) {
                    throw new QuizException("Для CHOICE ожидается формат: CHOICE|вопрос|ответ|вар1;вар2;...");
                }
                List<String> options = Arrays.stream(parts[3].split(";", -1))
                        .map(String::trim)
                        .toList();
                yield create(QuestionType.MULTIPLE_CHOICE, parts[1], parts[2], options);
            }
            case "TRUE_FALSE" -> {
                if (parts.length != 3) {
                    throw new QuizException("Для TRUE_FALSE ожидается формат: TRUE_FALSE|вопрос|true/false");
                }
                yield create(QuestionType.TRUE_FALSE, parts[1], parts[2], List.of());
            }
            case "TEXT" -> {
                if (parts.length != 3) {
                    throw new QuizException("Для TEXT ожидается формат: TEXT|вопрос|ответ");
                }
                yield create(QuestionType.TEXT, parts[1], parts[2], List.of());
            }
            default -> {
                if (parts.length != 2) {
                    throw new QuizException("Неверный формат строки. Ожидается 'вопрос|ответ': " + line);
                }
                yield create(QuestionType.TEXT, parts[0], parts[1], List.of());
            }
        };
    }

    public static Question create(
            QuestionType type,
            String text,
            String correctAnswer,
            List<String> options
    ) throws QuizException {
        if (type == null) {
            throw new QuizException("Не выбран тип вопроса");
        }
        String cleanText = validateField(text, "Текст вопроса");
        String cleanAnswer = validateField(correctAnswer, "Правильный ответ");

        try {
            return switch (type) {
                case TEXT -> new TextQuestion(cleanText, cleanAnswer);
                case TRUE_FALSE -> new TrueFalseQuestion(cleanText, cleanAnswer);
                case MULTIPLE_CHOICE -> {
                    if (options == null || options.size() < 2) {
                        throw new QuizException("Укажите минимум 2 варианта ответа через ';'");
                    }
                    for (String opt : options) {
                        String cleanOpt = validateField(opt, "Вариант ответа");
                        if (cleanOpt.contains(";")) {
                            throw new QuizException("Вариант ответа не должен содержать символ ';'");
                        }
                    }
                    yield new MultipleChoiceQuestion(cleanText, cleanAnswer, options);
                }
            };
        } catch (IllegalArgumentException e) {
            throw new QuizException(e.getMessage(), e);
        }
    }

    private static String validateField(String value, String fieldName) throws QuizException {
        if (value == null || value.isBlank()) {
            throw new QuizException(fieldName + " не может быть пустым");
        }
        if (value.contains("|")) {
            throw new QuizException(fieldName + " не должен содержать служебный символ '|'");
        }
        return value.trim();
    }
}