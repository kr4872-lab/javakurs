package org.example;

import org.example.model.Sentence;
import org.example.model.TextDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextServiceTest {

    private final TextParser parser = new TextParser();
    private final TextService service = new TextService();

    @Test
    void testWhitespaceNormalization() {
        String raw = "Java\t\t—   это   язык.\t\t  ООП   важно!";
        TextDocument doc = parser.parse(raw);

        assertEquals("Java — это язык. ООП важно!", doc.toText());
    }

    @Test
    void testSortSentencesByWordCount() {
        String raw = "Инкапсуляция,   наследование и полиморфизм — основы ООП.\n"
                + "Компилятор!\n"
                + "Классы\tхранят   данные.";

        TextDocument doc = parser.parse(raw);
        List<Sentence> sorted = service.sortSentencesByWordCount(doc);

        assertEquals(3, sorted.size());
        assertEquals(1, sorted.get(0).getWordCount());
        assertEquals("Компилятор!", sorted.get(0).toText());

        assertEquals(3, sorted.get(1).getWordCount());
        assertEquals("Классы хранят данные.", sorted.get(1).toText());

        assertEquals(6, sorted.get(2).getWordCount());
        assertEquals("Инкапсуляция, наследование и полиморфизм — основы ООП.", sorted.get(2).toText());
    }

    @Test
    void testProcessFile(@TempDir Path tempDir) throws IOException {
        Path input = tempDir.resolve("input.txt");
        Path output = tempDir.resolve("output.txt");

        String content = "Первое\t\tдлинное   предложение из пяти слов.\nКороткое.\nДва   слова.";
        Files.writeString(input, content, StandardCharsets.UTF_8);

        service.processFile(input, output);

        List<String> lines = Files.readAllLines(output, StandardCharsets.UTF_8);
        assertEquals(List.of(
                "Короткое.",
                "Два слова.",
                "Первое длинное предложение из пяти слов."
        ), lines);
    }
}