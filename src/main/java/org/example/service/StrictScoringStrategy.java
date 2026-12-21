package org.example.service;

public class StrictScoringStrategy implements ScoringStrategy {

    @Override
    public String getName() {
        return "Строгий (-0.5 за ошибку)";
    }

    @Override
    public String getDescription() {
        return "+1 балл за правильный ответ, -0.5 балла за ошибку (минимум 0)";
    }

    @Override
    public double calculateScore(int correctAnswers, int wrongAnswers, int totalQuestions) {
        double raw = correctAnswers - wrongAnswers * 0.5;
        return Math.max(0.0, raw);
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
        if (percentage >= 80.0) return "Отличный результат в строгом режиме!";
        if (percentage >= 60.0) return "Хорошо";
        if (percentage >= 40.0) return "Удовлетворительно";
        return "Стоит повторить теорию";
    }
}