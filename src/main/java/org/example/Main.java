package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.controller.QuizController;
import org.example.repository.FileHighScoreRepository;
import org.example.repository.FileQuestionRepository;
import org.example.repository.HighScoreRepository;
import org.example.repository.QuestionRepository;
import org.example.service.QuizService;
import org.example.view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

public class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        LOG.info("Запуск GUI-приложения «Викторина (Quiz)»");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOG.warn("Не удалось применить системную тему оформления Swing: {}", e.getMessage());
        }

        QuestionRepository questionRepository = new FileQuestionRepository(Path.of("questions.txt"));
        HighScoreRepository highScoreRepository = new FileHighScoreRepository(Path.of("highscore.txt"));
        QuizService quizService = new QuizService(questionRepository, highScoreRepository);
        QuizController controller = new QuizController(quizService);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
            LOG.info("Главное окно приложения отображено");
        });
    }
}