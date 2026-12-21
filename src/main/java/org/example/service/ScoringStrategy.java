package org.example.service;

public interface ScoringStrategy {
    String getName();

    String getDescription();

    double calculateScore(int correctAnswers, int wrongAnswers, int totalQuestions);

    double getMaxScore(int totalQuestions);

    double calculatePercentage(int correctAnswers, int wrongAnswers, int totalQuestions);

    String evaluateGrade(double percentage);
}