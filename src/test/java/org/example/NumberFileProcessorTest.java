package org.example;

import org.example.exception.LocalizedNumberException;
import org.example.model.CalculationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NumberFileProcessorTest {

    private final NumberFileProcessor processor = new NumberFileProcessor();

    @Test
    void testValidFileWithDifferentLocales(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("valid.txt");
        String content = """
                en-US;1,234.5
                ru-RU;45,5
                de-DE;1.000,25
                fr-FR;19,75
                """;
        Files.writeString(file, content, StandardCharsets.UTF_8);

        CalculationResult result = processor.processFile(file);

        assertEquals(List.of(1234.5, 45.5, 1000.25, 19.75), result.numbers());
        assertEquals(2300.0, result.sum(), 1e-6);
        assertEquals(575.0, result.average(), 1e-6);
    }

    @Test
    void testMissingFileThrowsNoSuchFileException(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("does_not_exist.txt");
        assertThrows(NoSuchFileException.class, () -> processor.processFile(missing));
    }

    @Test
    void testEmptyFileThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path empty = tempDir.resolve("empty.txt");
        Files.writeString(empty, "   \n\t\n", StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(empty));
    }

    @Test
    void testMalformedRecordThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path badFormat = tempDir.resolve("bad_format.txt");
        Files.writeString(badFormat, "en-US;10.5\njust_a_number_without_locale\n", StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(badFormat));
    }

    @Test
    void testMissingNumberValueThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path missingVal = tempDir.resolve("missing_val.txt");
        Files.writeString(missingVal, "ru-RU;\n", StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(missingVal));
    }

    @Test
    void testInvalidLocaleThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path badLocale = tempDir.resolve("bad_locale.txt");
        Files.writeString(badLocale, "xx-YY;12.5\n", StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(badLocale));
    }

    @Test
    void testInvalidNumberValueThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path garbageTail = tempDir.resolve("garbage.txt");
        Files.writeString(garbageTail, "en-US;12.5abc\n", StandardCharsets.UTF_8);
        assertThrows(LocalizedNumberException.class, () -> processor.processFile(garbageTail));


        Path wrongSeparator = tempDir.resolve("wrong_sep.txt");
        Files.writeString(wrongSeparator, "ru-RU;12.5\n", StandardCharsets.UTF_8);
        assertThrows(LocalizedNumberException.class, () -> processor.processFile(wrongSeparator));
    }

    @Test
    void testNumberExceedingMaxDoubleThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path overflow = tempDir.resolve("overflow.txt");
        String hugeNumber = "en-US;" + "9".repeat(310) + "\n";
        Files.writeString(overflow, hugeNumber, StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(overflow));
    }

    @Test
    void testSumOverflowThrowsCustomException(@TempDir Path tempDir) throws IOException {
        Path sumOverflow = tempDir.resolve("sum_overflow.txt");
        String line = "en-US;1" + "0".repeat(308) + "\n";
        Files.writeString(sumOverflow, line + line, StandardCharsets.UTF_8);

        assertThrows(LocalizedNumberException.class, () -> processor.processFile(sumOverflow));
    }
}