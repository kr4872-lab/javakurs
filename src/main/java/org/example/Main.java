package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Sentence;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        Path inputPath = Path.of("input.txt");
        Path outputPath = Path.of("output.txt");

        TextService service = new TextService();
        try {
            List<Sentence> sorted = service.processFile(inputPath, outputPath);
            for (Sentence sentence : sorted) {
                System.out.println("[" + sentence.getWordCount() + " сл.] " + sentence.toText());
            }
        } catch (IOException e) {
            LOG.error("Ошибка при работе с файлами", e);
        }
    }
}