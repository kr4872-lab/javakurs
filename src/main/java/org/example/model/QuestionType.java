package org.example.model;

public enum QuestionType {
    TEXT("Текстовый ответ"),
    MULTIPLE_CHOICE("Выбор варианта"),
    TRUE_FALSE("Да / Нет");

    private final String displayName;

    QuestionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}