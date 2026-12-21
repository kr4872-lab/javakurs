package org.example.model;

import java.util.List;

public class QuizSession {
    private final List<Question> questions;
    private final String playerName;
    private int currentIndex;
    private int correctCount;
    private int wrongCount;

    public QuizSession(List<Question> questions, String playerName) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("Список вопросов для раунда не может быть пустым");
        }
        this.questions = List.copyOf(questions);
        this.playerName = (playerName == null || playerName.isBlank()) ? "Игрок" : playerName.trim();
        this.currentIndex = 0;
        this.correctCount = 0;
        this.wrongCount = 0;
    }

    public Question getCurrentQuestion() {
        if (isFinished()) {
            throw new IllegalStateException("Все вопросы текущего раунда уже пройдены");
        }
        return questions.get(currentIndex);
    }

    public void recordAnswer(boolean correct) {
        if (isFinished()) {
            throw new IllegalStateException("Раунд уже завершён");
        }
        if (correct) {
            correctCount++;
        } else {
            wrongCount++;
        }
        currentIndex++;
    }

    public boolean isFinished() {
        return currentIndex >= questions.size();
    }

    public int getCurrentQuestionNumber() {
        return currentIndex + 1;
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public String getPlayerName() {
        return playerName;
    }

    public List<Question> getQuestions() {
        return questions;
    }
}