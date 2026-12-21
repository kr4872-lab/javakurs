package org.example.view;

import org.example.controller.QuizController;
import org.example.exception.QuizException;
import org.example.model.MultipleChoiceQuestion;
import org.example.model.Question;
import org.example.model.QuestionType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.List;

public class QuestionManagerDialog extends JDialog {
    private final QuizController controller;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"№", "Тип", "Вопрос", "Ответ", "Варианты"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JComboBox<QuestionType> typeCombo = new JComboBox<>(QuestionType.values());
    private final JTextField questionField = new JTextField(28);
    private final JTextField textAnswerField = new JTextField(28);
    private final JComboBox<String> boolAnswerCombo = new JComboBox<>(new String[]{"Да", "Нет"});
    private final CardLayout answerCardLayout = new CardLayout();
    private final JPanel answerCardPanel = new JPanel(answerCardLayout);
    private final JTextField optionsField = new JTextField(28);

    public QuestionManagerDialog(JFrame owner, QuizController controller) {
        super(owner, "Управление банком вопросов (questions.txt)", true);
        this.controller = controller;

        setMinimumSize(new Dimension(760, 480));
        buildUi();
        reloadTable();
        updateFormState();
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(180);

        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Добавить новый вопрос"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Тип вопроса:"), gbc);
        gbc.gridx = 1;
        typeCombo.addActionListener(e -> updateFormState());
        form.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Текст вопроса:"), gbc);
        gbc.gridx = 1;
        form.add(questionField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Правильный ответ:"), gbc);
        answerCardPanel.add(textAnswerField, "TEXT");
        answerCardPanel.add(boolAnswerCombo, "BOOL");
        gbc.gridx = 1;
        form.add(answerCardPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Варианты (через ';'):"), gbc);
        gbc.gridx = 1;
        form.add(optionsField, gbc);

        JPanel actions = new JPanel();
        JButton addButton = new JButton("Добавить");
        JButton deleteButton = new JButton("Удалить выбранный");
        JButton closeButton = new JButton("Закрыть");

        addButton.addActionListener(e -> onAdd());
        deleteButton.addActionListener(e -> onDelete());
        closeButton.addActionListener(e -> dispose());

        actions.add(addButton);
        actions.add(deleteButton);
        actions.add(closeButton);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.add(form, BorderLayout.CENTER);
        south.add(actions, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void updateFormState() {
        QuestionType selected = (QuestionType) typeCombo.getSelectedItem();
        if (selected == QuestionType.TRUE_FALSE) {
            answerCardLayout.show(answerCardPanel, "BOOL");
            optionsField.setEnabled(false);
            optionsField.setText("");
        } else if (selected == QuestionType.MULTIPLE_CHOICE) {
            answerCardLayout.show(answerCardPanel, "TEXT");
            optionsField.setEnabled(true);
        } else {
            answerCardLayout.show(answerCardPanel, "TEXT");
            optionsField.setEnabled(false);
            optionsField.setText("");
        }
    }

    private void reloadTable() {
        tableModel.setRowCount(0);
        try {
            List<Question> questions = controller.loadQuestions();
            for (int i = 0; i < questions.size(); i++) {
                Question q = questions.get(i);
                String options = (q instanceof MultipleChoiceQuestion mc)
                        ? String.join("; ", mc.getOptions())
                        : "—";
                tableModel.addRow(new Object[]{
                        i + 1, q.getType().getDisplayName(), q.getText(), q.getDisplayCorrectAnswer(), options
                });
            }
        } catch (QuizException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAdd() {
        QuestionType type = (QuestionType) typeCombo.getSelectedItem();
        String text = questionField.getText();
        String answer = (type == QuestionType.TRUE_FALSE)
                ? String.valueOf(boolAnswerCombo.getSelectedItem())
                : textAnswerField.getText();

        List<String> options = List.of();
        if (type == QuestionType.MULTIPLE_CHOICE && !optionsField.getText().isBlank()) {
            options = Arrays.stream(optionsField.getText().split(";", -1))
                    .map(String::trim)
                    .toList();
        }

        try {
            controller.addQuestion(type, text, answer, options);
            questionField.setText("");
            textAnswerField.setText("");
            optionsField.setText("");
            reloadTable();
            JOptionPane.showMessageDialog(this, "Вопрос успешно добавлен.", "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (QuizException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка валидации", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onDelete() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите строку в таблице.", "Подсказка", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Удалить выбранный вопрос из файла?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.deleteQuestion(selectedRow);
            reloadTable();
        } catch (QuizException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
}