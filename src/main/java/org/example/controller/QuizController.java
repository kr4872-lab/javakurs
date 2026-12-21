package org.example.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.QuizException;
import org.example.model.HighScoreRecord;
import org.example.model.Question;
import org.example.model.QuestionType;
import org.example.model.QuizResult;
import org.example.model.QuizSession;
import org.example.service.QuizService;
import org.example.service.ScoringStrategy;
import org.example.service.StandardScoringStrategy;
import org.example.service.StrictScoringStrategy;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class QuizController {
    private static final Logger LOG = LogManager.getLogger(QuizController.class);

    private final QuizService quizService;
    private final List<ScoringStrategy> availableStrategies;
    private ScoringStrategy activeStrategy;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
        this.availableStrategies = List.of(
                new StandardScoringStrategy(),
                new StrictScoringStrategy()
        );
        this.activeStrategy = availableStrategies.get(0);
    }

    public List<ScoringStrategy> getAvailableStrategies() {
        return availableStrategies;
    }

    public ScoringStrategy getActiveStrategy() {
        return activeStrategy;
    }

    public void setActiveStrategy(ScoringStrategy strategy) {
        if (strategy != null) {
            this.activeStrategy = strategy;
            LOG.info("Выбрана стратегия подсчёта: '{}'", strategy.getName());
        }
    }

    public List<Question> loadQuestions() throws QuizException {
        try {
            return quizService.getAllQuestions();
        } catch (IOException e) {
            LOG.error("Ошибка чтения файла вопросов", e);
            throw new QuizException("Не удалось прочитать файл вопросов. Проверьте доступ к questions.txt.");
        }
    }

    public Optional<HighScoreRecord> loadHighScore() throws QuizException {
        try {
            return quizService.getHighScore();
        } catch (IOException e) {
            LOG.error("Ошибка чтения файла рекордов", e);
            throw new QuizException("Не удалось прочитать файл рекордов (highscore.txt).");
        }
    }

    public QuizSession startQuiz(String playerName) throws QuizException {
        try {
            return quizService.startQuiz(playerName, QuizService.DEFAULT_ROUND_SIZE);
        } catch (IOException e) {
            LOG.error("Ошибка загрузки вопросов при старте раунда", e);
            throw new QuizException("Ошибка чтения файла questions.txt при старте викторины.");
        }
    }

    public boolean submitAnswer(QuizSession session, String userAnswer) throws QuizException {
        return quizService.submitAnswer(session, userAnswer);
    }

    public QuizResult finishQuiz(QuizSession session) throws QuizException {
        try {
            return quizService.finishQuiz(session, activeStrategy);
        } catch (IOException e) {
            LOG.error("Ошибка сохранения результата в highscore.txt", e);
            throw new QuizException("Не удалось сохранить новый рекорд в highscore.txt.");
        }
    }

    public void addQuestion(
            QuestionType type,
            String text,
            String correctAnswer,
            List<String> options
    ) throws QuizException {
        try {
            quizService.addQuestion(type, text, correctAnswer, options);
        } catch (IOException e) {
            LOG.error("Ошибка записи нового вопроса в questions.txt", e);
            throw new QuizException("Не удалось сохранить вопрос в файл questions.txt.");
        }
    }

    public void deleteQuestion(int index) throws QuizException {
        try {
            quizService.deleteQuestion(index);
        } catch (IOException e) {
            LOG.error("Ошибка удаления вопроса из questions.txt", e);
            throw new QuizException("Не удалось обновить файл questions.txt после удаления.");
        }
    }
}