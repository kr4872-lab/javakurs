package org.example.view;

import org.example.controller.QuizController;
import org.example.exception.QuizException;
import org.example.model.MultipleChoiceQuestion;
import org.example.model.Question;
import org.example.model.QuizResult;
import org.example.model.QuizSession;
import org.example.model.TrueFalseQuestion;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Enumeration;
import javax.swing.AbstractButton;

public class QuizDialog extends JDialog {
    private final QuizController controller;
    private final QuizSession session;

    private final JLabel progressLabel = new JLabel();
    private final JLabel typeLabel = new JLabel();
    private final JTextArea questionArea = new JTextArea(4, 40);
    private final JLabel hintLabel = new JLabel();
    private final JPanel answerPanel = new JPanel();
    private final JTextField textAnswerField = new JTextField(26);
    private ButtonGroup choiceGroup = new ButtonGroup();

    private QuizResult result;

    public QuizDialog(JFrame owner, QuizController controller, QuizSession session) {
        super(owner, "Прохождение викторины — " + session.getPlayerName(), true);
        this.controller = controller;
        this.session = session;

        setMinimumSize(new Dimension(560, 390));
        setSize(560, 390);
        buildUi();
        renderCurrentQuestion();
        setLocationRelativeTo(owner);
    }

    public QuizResult getResult() {
        return result;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel top = new JPanel(new BorderLayout());
        progressLabel.setFont(progressLabel.getFont().deriveFont(Font.BOLD, 15f));
        typeLabel.setFont(typeLabel.getFont().deriveFont(Font.ITALIC, 12f));
        top.add(progressLabel, BorderLayout.WEST);
        top.add(typeLabel, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        questionArea.setEditable(false);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        questionArea.setFont(questionArea.getFont().deriveFont(15f));
        questionArea.setBackground(root.getBackground());
        JScrollPane scroll = new JScrollPane(questionArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Вопрос"));
        scroll.setAlignmentX(LEFT_ALIGNMENT);
        center.add(scroll);

        center.add(Box.createVerticalStrut(10));
        hintLabel.setFont(hintLabel.getFont().deriveFont(Font.ITALIC, 11.5f));
        hintLabel.setAlignmentX(LEFT_ALIGNMENT);
        center.add(hintLabel);

        center.add(Box.createVerticalStrut(8));
        answerPanel.setLayout(new BoxLayout(answerPanel, BoxLayout.Y_AXIS));
        answerPanel.setBorder(BorderFactory.createTitledBorder("Ваш ответ"));
        answerPanel.setAlignmentX(LEFT_ALIGNMENT);
        center.add(answerPanel);

        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton submitButton = new JButton("Ответить");
        JButton cancelButton = new JButton("Прервать раунд");

        submitButton.addActionListener(e -> onSubmit());
        cancelButton.addActionListener(e -> onCancel());

        bottom.add(submitButton);
        bottom.add(cancelButton);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(submitButton);
    }

    private void renderCurrentQuestion() {
        Question q = session.getCurrentQuestion();
        progressLabel.setText("Вопрос " + session.getCurrentQuestionNumber() + " из " + session.getTotalQuestions());
        typeLabel.setText(q.getType().getDisplayName());
        questionArea.setText(q.getText());
        hintLabel.setText(q.getFormatHint());

        answerPanel.removeAll();
        choiceGroup = new ButtonGroup();

        if (q instanceof MultipleChoiceQuestion mc) {
            for (String option : mc.getOptions()) {
                JRadioButton rb = new JRadioButton(option);
                choiceGroup.add(rb);
                answerPanel.add(rb);
            }
        } else if (q instanceof TrueFalseQuestion) {
            JRadioButton yes = new JRadioButton("Да");
            JRadioButton no = new JRadioButton("Нет");
            choiceGroup.add(yes);
            choiceGroup.add(no);
            answerPanel.add(yes);
            answerPanel.add(no);
        } else {
            textAnswerField.setText("");
            textAnswerField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            answerPanel.add(textAnswerField);
            textAnswerField.requestFocusInWindow();
        }

        answerPanel.revalidate();
        answerPanel.repaint();
    }

    private String readUserInput() {
        Question q = session.getCurrentQuestion();
        if (q instanceof MultipleChoiceQuestion || q instanceof TrueFalseQuestion) {
            Enumeration<AbstractButton> elements = choiceGroup.getElements();
            while (elements.hasMoreElements()) {
                AbstractButton button = elements.nextElement();
                if (button.isSelected()) {
                    return button.getText();
                }
            }
            return "";
        }
        return textAnswerField.getText();
    }

    private void onSubmit() {
        Question current = session.getCurrentQuestion();
        String userInput = readUserInput();

        try {
            boolean isCorrect = controller.submitAnswer(session, userInput);
            if (isCorrect) {
                JOptionPane.showMessageDialog(this, "Верно!", "Результат ответа", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Неверно. Правильный ответ: " + current.getDisplayCorrectAnswer(),
                        "Результат ответа",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            if (session.isFinished()) {
                result = controller.finishQuiz(session);
                dispose();
            } else {
                renderCurrentQuestion();
            }
        } catch (QuizException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Валидация", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onCancel() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Прервать текущий раунд? Результат не будет сохранён.",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            result = null;
            dispose();
        }
    }
}