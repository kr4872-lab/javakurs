package org.example.view;

import org.example.controller.QuizController;
import org.example.exception.QuizException;
import org.example.model.HighScoreRecord;
import org.example.model.QuizResult;
import org.example.model.QuizSession;
import org.example.service.ScoringStrategy;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class MainFrame extends JFrame {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final QuizController controller;

    private final JTextField playerNameField = new JTextField("Игрок", 18);
    private final JComboBox<ScoringStrategy> strategyCombo = new JComboBox<>();
    private final JLabel strategyHintLabel = new JLabel();
    private final JLabel questionCountLabel = new JLabel();
    private final JLabel highScoreLabel = new JLabel();

    public MainFrame(QuizController controller) {
        super("Викторина (Quiz) — Лаб 11");
        this.controller = controller;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 390));
        buildUi();
        refreshDashboard();
        pack();
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Викторина (Quiz)");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setHorizontalAlignment(JLabel.CENTER);
        root.add(title, BorderLayout.NORTH);

        // Центральная панель с настройками и статистикой
        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        center.add(new JLabel("Имя игрока:"), gbc);
        gbc.gridx = 1;
        center.add(playerNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        center.add(new JLabel("Режим подсчёта:"), gbc);
        for (ScoringStrategy strategy : controller.getAvailableStrategies()) {
            strategyCombo.addItem(strategy);
        }
        strategyCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ScoringStrategy strategy) {
                    setText(strategy.getName());
                }
                return this;
            }
        });
        strategyCombo.addActionListener(e -> {
            ScoringStrategy selected = (ScoringStrategy) strategyCombo.getSelectedItem();
            if (selected != null) {
                controller.setActiveStrategy(selected);
                strategyHintLabel.setText(selected.getDescription());
            }
        });
        gbc.gridx = 1;
        center.add(strategyCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        strategyHintLabel.setFont(strategyHintLabel.getFont().deriveFont(Font.ITALIC, 11.5f));
        strategyHintLabel.setText(controller.getActiveStrategy().getDescription());
        center.add(strategyHintLabel, gbc);

        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Состояние"));
        statsPanel.add(questionCountLabel);
        statsPanel.add(Box.createVerticalStrut(6));
        statsPanel.add(highScoreLabel);
        gbc.gridy = 3; gbc.insets = new Insets(12, 0, 6, 0);
        center.add(statsPanel, gbc);

        root.add(center, BorderLayout.CENTER);

        // Кнопки действий
        JPanel buttons = new JPanel();
        JButton startButton = new JButton("Начать викторину");
        JButton manageButton = new JButton("Управление вопросами");
        JButton exitButton = new JButton("Выход");

        startButton.addActionListener(e -> onStartQuiz());
        manageButton.addActionListener(e -> onManageQuestions());
        exitButton.addActionListener(e -> dispose());

        buttons.add(startButton);
        buttons.add(manageButton);
        buttons.add(exitButton);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void refreshDashboard() {
        try {
            int count = controller.loadQuestions().size();
            questionCountLabel.setText("Вопросов в файле questions.txt: " + count + " (в раунде до 5 случайных)");
        } catch (QuizException e) {
            questionCountLabel.setText("Вопросов в банке: ошибка чтения");
            showError(e.getMessage());
        }

        try {
            Optional<HighScoreRecord> best = controller.loadHighScore();
            if (best.isPresent()) {
                HighScoreRecord r = best.get();
                highScoreLabel.setText(String.format(
                        "Лучший результат: %s — %d/%d (%.1f%%, баллы: %.1f) [%s]",
                        r.playerName(), r.correctAnswers(), r.totalQuestions(),
                        r.percentage(), r.scorePoints(), r.achievedAt().format(DATE_FORMAT)
                ));
            } else {
                highScoreLabel.setText("Лучший результат: пока не установлен");
            }
        } catch (QuizException e) {
            highScoreLabel.setText("Лучший результат: ошибка чтения");
            showError(e.getMessage());
        }
    }

    private void onStartQuiz() {
        String name = playerNameField.getText();
        if (name == null || name.isBlank()) {
            JOptionPane.showMessageDialog(this, "Введите имя игрока.", "Валидация", JOptionPane.WARNING_MESSAGE);
            playerNameField.requestFocusInWindow();
            return;
        }
        try {
            QuizSession session = controller.startQuiz(name);
            QuizDialog quizDialog = new QuizDialog(this, controller, session);
            quizDialog.setVisible(true);

            QuizResult result = quizDialog.getResult();
            if (result != null) {
                ResultDialog resultDialog = new ResultDialog(this, session.getPlayerName(), result);
                resultDialog.setVisible(true);
            }
            refreshDashboard();
        } catch (QuizException e) {
            showError(e.getMessage());
        }
    }

    private void onManageQuestions() {
        QuestionManagerDialog dialog = new QuestionManagerDialog(this, controller);
        dialog.setVisible(true);
        refreshDashboard();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}