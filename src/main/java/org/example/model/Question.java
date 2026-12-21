package org.example.model;

public abstract class Question {
    private final String text;
    private final String correctAnswer;

    protected Question(String text, String correctAnswer) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Текст вопроса не может быть пустым");
        }
        if (correctAnswer == null || correctAnswer.isBlank()) {
            throw new IllegalArgumentException("Правильный ответ не может быть пустым");
        }
        this.text = text.trim();
        this.correctAnswer = correctAnswer.trim();
    }

    public String getText() {
        return text;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public abstract QuestionType getType();

    public abstract boolean checkAnswer(String userAnswer);

    public abstract String toFileLine();

    public abstract String getFormatHint();

    public String getDisplayCorrectAnswer() {
        return correctAnswer;
    }
}