package org.example.model;

import java.util.Locale;

public class TrueFalseQuestion extends Question {

    public TrueFalseQuestion(String text, String correctAnswer) {
        super(text, normalizeAnswer(correctAnswer));
    }

    private static String normalizeAnswer(String raw) {
        Boolean parsed = parseBooleanValue(raw);
        if (parsed == null) {
            throw new IllegalArgumentException("Для типа «Да / Нет» ответ должен быть true/false или да/нет");
        }
        return String.valueOf(parsed);
    }

    public static Boolean parseBooleanValue(String raw) {
        if (raw == null) {
            return null;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "true", "да", "yes" -> Boolean.TRUE;
            case "false", "нет", "no" -> Boolean.FALSE;
            default -> null;
        };
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        Boolean userBool = parseBooleanValue(userAnswer);
        Boolean correctBool = parseBooleanValue(getCorrectAnswer());
        return userBool != null && userBool.equals(correctBool);
    }

    @Override
    public String toFileLine() {
        return "TRUE_FALSE|" + getText() + "|" + getCorrectAnswer();
    }

    @Override
    public String getFormatHint() {
        return "Выберите «Да» или «Нет»";
    }

    @Override
    public String getDisplayCorrectAnswer() {
        return Boolean.parseBoolean(getCorrectAnswer()) ? "Да" : "Нет";
    }
}