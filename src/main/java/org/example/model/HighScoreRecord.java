package org.example.model;

import java.time.LocalDateTime;

public record HighScoreRecord(
        int correctAnswers,
        int totalQuestions,
        double scorePoints,
        double percentage,
        String playerName,
        LocalDateTime achievedAt
) {
    public HighScoreRecord {
        if (correctAnswers < 0 || totalQuestions < 0) {
            throw new IllegalArgumentException("Количество ответов и вопросов не может быть отрицательным");
        }
        playerName = (playerName == null || playerName.isBlank()) ? "Игрок" : playerName.trim();
        achievedAt = (achievedAt == null) ? LocalDateTime.now() : achievedAt;
    }
}