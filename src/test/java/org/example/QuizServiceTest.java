package org.example;

import org.example.exception.QuizException;
import org.example.model.HighScoreRecord;
import org.example.model.MultipleChoiceQuestion;
import org.example.model.Question;
import org.example.model.QuestionType;
import org.example.model.QuizResult;
import org.example.model.QuizSession;
import org.example.model.TextQuestion;
import org.example.model.TrueFalseQuestion;
import org.example.repository.FileHighScoreRepository;
import org.example.repository.FileQuestionRepository;
import org.example.repository.HighScoreRepository;
import org.example.repository.QuestionRepository;
import org.example.service.QuestionFactory;
import org.example.service.QuizService;
import org.example.service.ScoringStrategy;
import org.example.service.StandardScoringStrategy;
import org.example.service.StrictScoringStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private HighScoreRepository highScoreRepository;

    private QuizService quizService;

    @BeforeEach
    void setUp() {
        quizService = new QuizService(questionRepository, highScoreRepository, new Random(42));
    }

    @Test
    void testStartQuizSelectsFiveUniqueQuestions() throws Exception {
        List<Question> bank = List.of(
                new TextQuestion("Q1", "A1"),
                new TextQuestion("Q2", "A2"),
                new TextQuestion("Q3", "A3"),
                new TextQuestion("Q4", "A4"),
                new TextQuestion("Q5", "A5"),
                new TextQuestion("Q6", "A6"),
                new TextQuestion("Q7", "A7")
        );
        when(questionRepository.loadAll()).thenReturn(bank);

        QuizSession session = quizService.startQuiz("Андрей", 5);

        assertEquals(5, session.getTotalQuestions());
        assertEquals(5, session.getQuestions().stream().map(Question::getText).distinct().count());
        assertEquals("Андрей", session.getPlayerName());
        verify(questionRepository).loadAll();
    }

    @Test
    void testStartQuizUsesAllQuestionsWhenPoolSmallerThanRequested() throws Exception {
        when(questionRepository.loadAll()).thenReturn(List.of(
                new TextQuestion("Q1", "A1"),
                new TextQuestion("Q2", "A2")
        ));

        QuizSession session = quizService.startQuiz("  ", 5);

        assertEquals(2, session.getTotalQuestions());
        assertEquals("Игрок", session.getPlayerName());
    }

    @Test
    void testStandardScoringStrategyCalculatesScoreAndPercentage() {
        ScoringStrategy strategy = new StandardScoringStrategy();

        assertEquals(4.0, strategy.calculateScore(4, 1, 5), 1e-6);
        assertEquals(80.0, strategy.calculatePercentage(4, 1, 5), 1e-6);
        assertEquals("Хорошо", strategy.evaluateGrade(80.0));
    }

    @Test
    void testStrictScoringStrategyPenalizesWrongAnswersAndClampsAtZero() {
        ScoringStrategy strategy = new StrictScoringStrategy();

        assertEquals(2.5, strategy.calculateScore(3, 1, 4), 1e-6);
        assertEquals(62.5, strategy.calculatePercentage(3, 1, 4), 1e-6);
        assertEquals(0.0, strategy.calculateScore(1, 4, 5), 1e-6);
    }

    @Test
    void testFinishQuizSavesNewHighScoreWhenBetter() throws Exception {
        HighScoreRecord oldBest = new HighScoreRecord(2, 5, 2.0, 40.0, "Старый", LocalDateTime.now());
        when(highScoreRepository.load()).thenReturn(Optional.of(oldBest));

        QuizSession session = new QuizSession(List.of(
                new TextQuestion("Q1", "A1"),
                new TextQuestion("Q2", "A2")
        ), "Лидер");
        quizService.submitAnswer(session, "A1");
        quizService.submitAnswer(session, "A2");

        QuizResult result = quizService.finishQuiz(session, new StandardScoringStrategy());

        assertTrue(result.newRecord());
        assertEquals(100.0, result.percentage(), 1e-6);
        verify(highScoreRepository).save(any(HighScoreRecord.class));
    }

    @Test
    void testFinishQuizDoesNotOverwriteHighScoreWhenWorse() throws Exception {
        HighScoreRecord oldBest = new HighScoreRecord(5, 5, 5.0, 100.0, "Чемпион", LocalDateTime.now());
        when(highScoreRepository.load()).thenReturn(Optional.of(oldBest));

        QuizSession session = new QuizSession(List.of(
                new TextQuestion("Q1", "A1"),
                new TextQuestion("Q2", "A2")
        ), "Новичок");
        quizService.submitAnswer(session, "A1");
        quizService.submitAnswer(session, "неверно");

        QuizResult result = quizService.finishQuiz(session, new StandardScoringStrategy());

        assertFalse(result.newRecord());
        verify(highScoreRepository, never()).save(any(HighScoreRecord.class));
    }

    @Test
    void testQuestionFactoryParsesLegacyTextFormat() throws Exception {
        Question q = QuestionFactory.fromLine("Столица Беларуси?|Минск");

        assertInstanceOf(TextQuestion.class, q);
        assertEquals(QuestionType.TEXT, q.getType());
        assertTrue(q.checkAnswer("минск"));
        assertEquals("Столица Беларуси?|Минск", q.toFileLine());
    }

    @Test
    void testQuestionFactoryParsesMultipleChoiceAndTrueFalse() throws Exception {
        Question mc = QuestionFactory.fromLine("CHOICE|2+2?|4|3;4;5");
        Question tf = QuestionFactory.fromLine("TRUE_FALSE|Java типизированный язык?|true");

        assertInstanceOf(MultipleChoiceQuestion.class, mc);
        assertTrue(mc.checkAnswer("4"));
        assertFalse(mc.checkAnswer("5"));

        assertInstanceOf(TrueFalseQuestion.class, tf);
        assertTrue(tf.checkAnswer("Да"));
        assertFalse(tf.checkAnswer("Нет"));
    }

    @Test
    void testAddAndDeleteQuestionCallsRepositorySave() throws Exception {
        when(questionRepository.loadAll()).thenReturn(List.of(new TextQuestion("Q1", "A1")));

        quizService.addQuestion(QuestionType.TEXT, "Q2", "A2", List.of());
        verify(questionRepository).saveAll(anyList());

        quizService.deleteQuestion(0);
        verify(questionRepository, org.mockito.Mockito.times(2)).saveAll(anyList());
    }

    @Test
    void testStartQuizWithEmptyBankThrowsQuizException() throws IOException {
        when(questionRepository.loadAll()).thenReturn(List.of());

        assertThrows(QuizException.class, () -> quizService.startQuiz("Тест", 5));
    }

    @Test
    void testSubmitBlankAnswerThrowsQuizException() {
        QuizSession session = new QuizSession(List.of(new TextQuestion("Q1", "A1")), "Тест");

        assertThrows(QuizException.class, () -> quizService.submitAnswer(session, "   "));
        assertThrows(QuizException.class, () -> quizService.submitAnswer(session, null));
    }

    @Test
    void testAddDuplicateQuestionThrowsQuizException() throws IOException {
        when(questionRepository.loadAll()).thenReturn(List.of(new TextQuestion("Столица?", "Минск")));

        assertThrows(QuizException.class,
                () -> quizService.addQuestion(QuestionType.TEXT, "столица?", "Минск", List.of()));
        verify(questionRepository, never()).saveAll(anyList());
    }

    @Test
    void testQuestionFactoryRejectsMalformedLines() {
        assertThrows(QuizException.class, () -> QuestionFactory.fromLine("строка без разделителя"));
        assertThrows(QuizException.class, () -> QuestionFactory.fromLine("Вопрос без ответа|"));
        assertThrows(QuizException.class, () -> QuestionFactory.fromLine("CHOICE|Вопрос|A|толькоОдин"));
        assertThrows(QuizException.class, () -> QuestionFactory.fromLine("TRUE_FALSE|Вопрос|может быть"));
    }

    @ParameterizedTest
    @CsvSource({
            "Минск, минск, true",
            "Минск, '  МИНСК  ', true",
            "Минск, Брест, false",
            "final, FINAL, true",
            "final, static, false"
    })
    void testTextQuestionCheckAnswerParameterized(String correct, String userAnswer, boolean expected) {
        TextQuestion q = new TextQuestion("Вопрос", correct);
        assertEquals(expected, q.checkAnswer(userAnswer));
    }

    @Test
    void testFileRepositoriesPersistAndSkipInvalidLines(@TempDir Path tempDir) throws IOException {
        Path qFile = tempDir.resolve("questions.txt");
        Files.writeString(qFile,
                "Вопрос 1|Ответ 1\nбитая строка без палки\nTRUE_FALSE|Земля круглая?|true\n",
                StandardCharsets.UTF_8);

        FileQuestionRepository qRepo = new FileQuestionRepository(qFile);
        List<Question> loaded = qRepo.loadAll();
        assertEquals(2, loaded.size());

        Path hFile = tempDir.resolve("highscore.txt");
        FileHighScoreRepository hRepo = new FileHighScoreRepository(hFile);
        assertTrue(hRepo.load().isEmpty());

        HighScoreRecord saved = new HighScoreRecord(4, 5, 4.0, 80.0, "Андрей", LocalDateTime.of(2026, 12, 21, 10, 0));
        hRepo.save(saved);
        Optional<HighScoreRecord> loadedScore = hRepo.load();

        assertTrue(loadedScore.isPresent());
        assertEquals("Андрей", loadedScore.get().playerName());
        assertEquals(80.0, loadedScore.get().percentage(), 1e-6);
    }
}