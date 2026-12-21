package org.example.view;

import org.example.model.QuizResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class ResultDialog extends JDialog {

    public ResultDialog(JFrame owner, String playerName, QuizResult result) {
        super(owner, "Итоги викторины", true);
        setMinimumSize(new Dimension(420, 290));
        buildUi(playerName, result);
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi(String playerName, QuizResult result) {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel title = new JLabel(result.verdict(), JLabel.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        root.add(title, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(new JLabel("Игрок: " + playerName));
        info.add(Box.createVerticalStrut(6));
        info.add(new JLabel("Режим: " + result.strategyName()));
        info.add(Box.createVerticalStrut(6));
        info.add(new JLabel(String.format("Правильных ответов: %d из %d",
                result.correctAnswers(), result.totalQuestions())));
        info.add(Box.createVerticalStrut(6));
        info.add(new JLabel(String.format("Набрано баллов: %.1f из %.1f",
                result.scorePoints(), result.maxPossiblePoints())));
        info.add(Box.createVerticalStrut(6));
        info.add(new JLabel(String.format("Итоговый процент: %.1f%%", result.percentage())));

        if (result.newRecord()) {
            info.add(Box.createVerticalStrut(12));
            JLabel recordLabel = new JLabel("Новый рекорд! Результат записан в highscore.txt.");
            recordLabel.setFont(recordLabel.getFont().deriveFont(Font.BOLD));
            recordLabel.setForeground(new Color(0, 128, 0));
            info.add(recordLabel);
        }

        root.add(info, BorderLayout.CENTER);

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeButton);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(closeButton);
    }
}