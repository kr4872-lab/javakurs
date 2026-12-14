package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Lab8TasksTest {

    @Test
    void testAlphabetPositions() {
        String expectedEn =
                "A  b  C\n" +
                        "1  2  3";
        assertEquals(expectedEn, Lab8Tasks.alphabetPositions("A b! C"));

        String expectedRu =
                "Д  а  ё  ж\n" +
                        "5  1  7  8";
        assertEquals(expectedRu, Lab8Tasks.alphabetPositions("Да, ёж!"));
    }

    @Test
    void testCommonLetters() {
        String poem = "  Море моет маленький мыс, мрак миновал.";
        assertEquals("м", Lab8Tasks.commonLetters(poem));
        assertEquals("aple", Lab8Tasks.commonLetters("apple pale leap"));
    }

    @Test
    void testEncrypt() {
        assertEquals("lpdhgfeamijkocbn", Lab8Tasks.encrypt("abcdefghijklmnop"));
        assertThrows(IllegalArgumentException.class, () -> Lab8Tasks.encrypt("abcdefghijklmno"));
    }
}