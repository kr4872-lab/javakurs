package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Lab8Tasks {
    private static final Logger LOG = LogManager.getLogger(Lab8Tasks.class);

    //task2

    private static int getAlphabetIndex(char c) {
        c = Character.toLowerCase(c);
        if (c >= 'a' && c <= 'z') return c - 'a' + 1;
        String ruAlphabet = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        int idx = ruAlphabet.indexOf(c);
        return (idx >= 0) ? idx + 1 : 0;
    }

    public static String alphabetPositions(String text) {
        LOG.info("Обработка алфавита (String) для текста: {}", text);

        String onlyLetters = text.replaceAll("[^a-zA-Zа-яА-ЯёЁ]", "");
        if (onlyLetters.isEmpty()) return "";

        StringBuilder letters = new StringBuilder();
        StringBuilder numbers = new StringBuilder();

        for (int i = 0; i < onlyLetters.length(); i++) {
            char c = onlyLetters.charAt(i);
            letters.append(c).append("  ");
            numbers.append(String.format("%-3d", getAlphabetIndex(c)));
        }
        return letters.toString().stripTrailing() + "\n" + numbers.toString().stripTrailing();
    }

    // task16

    public static String commonLetters(String poem) {
        LOG.info("Поиск общих букв в стихотворении (Stream)");

        List<LinkedHashSet<String>> wordCharSets = Arrays.stream(poem.split("\\P{L}+"))
                .filter(w -> !w.isEmpty())
                .map(w -> Pattern.compile("")
                        .splitAsStream(w.toLowerCase())
                        .collect(Collectors.toCollection(LinkedHashSet::new)))
                .toList();

        if (wordCharSets.isEmpty()) return "";

        Set<String> commonChars = wordCharSets.stream()
                .reduce((set1, set2) -> {
                    set1.retainAll(set2);
                    return set1;
                })
                .orElse(new LinkedHashSet<>());

        return String.join("", commonChars);
    }

    // task C

    public static String encrypt(String text) {
        LOG.info("Шифрование текста (String), длина: {}", text.length());
        int n = (int) Math.sqrt(text.length());
        if (text.isEmpty() || n * n != text.length()) {
            LOG.error("Некорректная длина текста для шифрования: {}", text.length());
            throw new IllegalArgumentException("Длина текста не является квадратом (n^2)");
        }
        String[] chunks = text.split("(?<=\\G.{" + n + "})");
        char[][] matrix = new char[n][n];
        for (int i = 0; i < n; i++) {
            matrix[i] = chunks[i].toCharArray();
        }

        char[][] transformed = transformMatrix(matrix, n);
        return readSpiral(transformed, n);
    }

    private static char[][] transformMatrix(char[][] matrix, int n) {
        char[][] rotated = new char[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                rotated[j][n - 1 - i] = matrix[i][j];
            }
        }

        for (int i = 0; i < n / 2; i++) {
            char[] temp = rotated[i];
            rotated[i] = rotated[n - 1 - i];
            rotated[n - 1 - i] = temp;
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n - 1; j += 2) {
                char temp = rotated[i][j];
                rotated[i][j] = rotated[i][j + 1];
                rotated[i][j + 1] = temp;
            }
        }
        return rotated;
    }

    private static String readSpiral(char[][] matrix, int n) {
        StringBuilder sb = new StringBuilder();
        int top = 0, bottom = n - 1, left = 0, right = n - 1;

        while (top <= bottom && left <= right) {
            for (int i = left; i <= right; i++) sb.append(matrix[top][i]);
            top++;
            for (int i = top; i <= bottom; i++) sb.append(matrix[i][right]);
            right--;
            if (top <= bottom) {
                for (int i = right; i >= left; i--) sb.append(matrix[bottom][i]);
                bottom--;
            }
            if (left <= right) {
                for (int i = bottom; i >= top; i--) sb.append(matrix[i][left]);
                left++;
            }
        }
        return sb.toString();
    }
}