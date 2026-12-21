package org.example.service;

public class StandardScoringStrategy implements ScoringStrategy {

    @Override
    public String getName() {
        return "Стандартный";
    }

    @Override
    public String getDescription() {
        return "+1 балл за правильный ответ, без штрафа за ошибки";
    }

    @Override
    public double calculateScore(int correctAnswers, int wrongAnswers, int totalQuestions) {
        return Math.max(0, correctAnswers);
    }

    @Override
    public double getMaxScore(int totalQuestions) {
        return totalQuestions;
    }

    @Override
    public double calculatePercentage(int correctAnswers, int wrongAnswers, int totalQuestions) {
        if (totalQuestions <= 0) {
            return 0.0;
        }
        return (calculateScore(correctAnswers, wrongAnswers, totalQuestions) * 100.0) / totalQuestions;
    }

    @Override
    public String evaluateGrade(double percentage) {
        if (percentage >= 90.0) return "Отлично!";
        if (percentage >= 70.0) return "Хорошо";
        if (percentage >= 50.0) return "Удовлетворительно";
        return "Попробуйте ещё раз";
    }
}