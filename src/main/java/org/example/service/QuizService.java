package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.QuizException;
import org.example.model.HighScoreRecord;
import org.example.model.Question;
import org.example.model.QuestionType;
import org.example.model.QuizResult;
import org.example.model.QuizSession;
import org.example.repository.HighScoreRepository;
import org.example.repository.QuestionRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class QuizService {
    private static final Logger LOG = LogManager.getLogger(QuizService.class);

    public static final int DEFAULT_ROUND_SIZE = 5;

    private final QuestionRepository questionRepository;
    private final HighScoreRepository highScoreRepository;
    private final Random random;

    public QuizService(QuestionRepository questionRepository, HighScoreRepository highScoreRepository) {
        this(questionRepository, highScoreRepository, new Random());
    }

    public QuizService(
            QuestionRepository questionRepository,
            HighScoreRepository highScoreRepository,
            Random random
    ) {
        this.questionRepository = questionRepository;
        this.highScoreRepository = highScoreRepository;
        this.random = random;
    }

    public List<Question> getAllQuestions() throws IOException {
        return questionRepository.loadAll();
    }

    public Optional<HighScoreRecord> getHighScore() throws IOException {
        return highScoreRepository.load();
    }

    public QuizSession startQuiz(String playerName, int requestedCount) throws QuizException, IOException {
        if (requestedCount <= 0) {
            throw new QuizException("Количество вопросов в раунде должно быть больше 0");
        }

        List<Question> pool = new ArrayList<>(questionRepository.loadAll());
        if (pool.isEmpty()) {
            LOG.warn("Попытка начать викторину при пустом банке вопросов");
            throw new QuizException("В банке нет ни одного корректного вопроса. Добавьте вопросы в редакторе.");
        }

        Collections.shuffle(pool, random);
        int actualCount = Math.min(requestedCount, pool.size());
        List<Question> selected = pool.subList(0, actualCount);

        QuizSession session = new QuizSession(selected, playerName);
        LOG.info("Начат раунд викторины: игрок='{}', вопросов={}", session.getPlayerName(), actualCount);
        LOG.debug("Выбрано вопросов из общего пула {} -> {}", pool.size(), actualCount);
        return session;
    }

    public boolean submitAnswer(QuizSession session, String userAnswer) throws QuizException {
        if (session == null || session.isFinished()) {
            throw new QuizException("Активная сессия викторины отсутствует или уже завершена");
        }
        if (userAnswer == null || userAnswer.isBlank()) {
            LOG.warn("Игрок '{}' попытался отправить пустой ответ", session.getPlayerName());
            throw new QuizException("Ответ не может быть пустым");
        }

        Question question = session.getCurrentQuestion();
        boolean isCorrect = question.checkAnswer(userAnswer);
        session.recordAnswer(isCorrect);

        LOG.debug("Вопрос '{}' | ответ='{}' | результат={}",
                question.getText(), userAnswer.trim(), isCorrect ? "ВЕРНО" : "ОШИБКА");
        return isCorrect;
    }

    public QuizResult finishQuiz(QuizSession session, ScoringStrategy strategy) throws QuizException, IOException {
        if (session == null) {
            throw new QuizException("Сессия викторины не задана");
        }
        if (strategy == null) {
            throw new QuizException("Не выбрана стратегия подсчёта баллов");
        }

        int correct = session.getCorrectCount();
        int wrong = session.getWrongCount();
        int total = session.getTotalQuestions();

        double scorePoints = strategy.calculateScore(correct, wrong, total);
        double maxPoints = strategy.getMaxScore(total);
        double percentage = strategy.calculatePercentage(correct, wrong, total);
        String verdict = strategy.evaluateGrade(percentage);

        Optional<HighScoreRecord> existing = highScoreRepository.load();
        boolean isNewRecord = existing.isEmpty()
                || percentage > existing.get().percentage() + 1e-9
                || (Math.abs(percentage - existing.get().percentage()) <= 1e-9
                && correct > existing.get().correctAnswers());

        if (isNewRecord) {
            HighScoreRecord record = new HighScoreRecord(
                    correct, total, scorePoints, percentage, session.getPlayerName(), LocalDateTime.now()
            );
            highScoreRepository.save(record);
        }

        LOG.info("Раунд завершён: игрок='{}', верно={}/{}, баллы={}/{}, {}%, режим='{}', новыйРекорд={}",
                session.getPlayerName(), correct, total, scorePoints, maxPoints,
                String.format("%.1f", percentage), strategy.getName(), isNewRecord);

        return new QuizResult(correct, total, scorePoints, maxPoints, percentage, strategy.getName(), verdict, isNewRecord);
    }

    public void addQuestion(
            QuestionType type,
            String text,
            String correctAnswer,
            List<String> options
    ) throws QuizException, IOException {
        Question newQuestion = QuestionFactory.create(type, text, correctAnswer, options);
        List<Question> existing = new ArrayList<>(questionRepository.loadAll());

        boolean duplicate = existing.stream()
                .anyMatch(q -> q.getText().equalsIgnoreCase(newQuestion.getText()));
        if (duplicate) {
            LOG.warn("Отклонён дубликат вопроса: '{}'", newQuestion.getText());
            throw new QuizException("Вопрос с таким текстом уже существует");
        }

        existing.add(newQuestion);
        questionRepository.saveAll(existing);
        LOG.info("Добавлен новый вопрос типа {}: '{}'", type, newQuestion.getText());
    }

    public void deleteQuestion(int index) throws QuizException, IOException {
        List<Question> existing = new ArrayList<>(questionRepository.loadAll());
        if (index < 0 || index >= existing.size()) {
            throw new QuizException("Выбран несуществующий вопрос для удаления");
        }
        Question removed = existing.remove(index);
        questionRepository.saveAll(existing);
        LOG.info("Удалён вопрос: '{}'", removed.getText());
    }
}