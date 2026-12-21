package org.example.model;

import java.util.List;

public class MultipleChoiceQuestion extends Question {
    private final List<String> options;

    public MultipleChoiceQuestion(String text, String correctAnswer, List<String> options) {
        super(text, correctAnswer);
        if (options == null || options.size() < 2) {
            throw new IllegalArgumentException("Для вопроса с выбором нужно минимум 2 варианта ответа");
        }
        List<String> cleaned = options.stream()
                .map(opt -> opt == null ? "" : opt.trim())
                .toList();
        if (cleaned.stream().anyMatch(String::isEmpty)) {
            throw new IllegalArgumentException("Варианты ответа не могут быть пустыми");
        }
        boolean hasCorrect = cleaned.stream()
                .anyMatch(opt -> opt.equalsIgnoreCase(getCorrectAnswer()));
        if (!hasCorrect) {
            throw new IllegalArgumentException("Правильный ответ должен присутствовать среди вариантов");
        }
        this.options = List.copyOf(cleaned);
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        return userAnswer != null
                && userAnswer.trim().equalsIgnoreCase(getCorrectAnswer());
    }

    @Override
    public String toFileLine() {
        return "CHOICE|" + getText() + "|" + getCorrectAnswer() + "|" + String.join(";", options);
    }

    @Override
    public String getFormatHint() {
        return "Выберите один правильный вариант из списка";
    }
}