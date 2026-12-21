package org.example.model;

public record QuizResult(
        int correctAnswers,
        int totalQuestions,
        double scorePoints,
        double maxPossiblePoints,
        double percentage,
        String strategyName,
        String verdict,
        boolean newRecord
) {
}