package org.example.model;

public class TextQuestion extends Question {

    public TextQuestion(String text, String correctAnswer) {
        super(text, correctAnswer);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TEXT;
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        return userAnswer != null
                && userAnswer.trim().equalsIgnoreCase(getCorrectAnswer());
    }

    @Override
    public String toFileLine() {
        return getText() + "|" + getCorrectAnswer();
    }

    @Override
    public String getFormatHint() {
        return "Введите текстовый ответ (регистр букв не учитывается)";
    }
}