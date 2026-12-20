package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.LocalizedNumberException;
import org.example.model.CalculationResult;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class NumberFileProcessor {
    private static final Logger LOG = LogManager.getLogger(NumberFileProcessor.class);

    private static final BigDecimal MAX_DOUBLE = BigDecimal.valueOf(Double.MAX_VALUE);

    private static final Set<String> AVAILABLE_LOCALE_TAGS = Arrays.stream(Locale.getAvailableLocales())
            .filter(locale -> !locale.getLanguage().isEmpty())
            .map(locale -> locale.toLanguageTag().toLowerCase(Locale.ROOT))
            .collect(Collectors.toSet());

    public CalculationResult processFile(Path filePath) throws IOException, LocalizedNumberException {
        if (filePath == null) {
            throw new LocalizedNumberException("Путь к файлу не задан (null)");
        }

        LOG.info("Открытие файла: {}", filePath.toAbsolutePath());
        List<Double> numbers = new ArrayList<>();
        double sum = 0.0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                double value = parseRecord(line, lineNumber);
                numbers.add(value);

                sum += value;
                if (Double.isInfinite(sum) || Double.isNaN(sum)) {
                    throw new LocalizedNumberException(
                            "Переполнение при вычислении суммы на строке " + lineNumber);
                }
            }
        }

        if (numbers.isEmpty()) {
            throw new LocalizedNumberException("В файле отсутствуют записи с числами");
        }

        double average = sum / numbers.size();
        LOG.info("Успешно прочитано чисел: {}, сумма: {}, среднее: {}", numbers.size(), sum, average);
        return new CalculationResult(numbers, sum, average);
    }

    private double parseRecord(String line, int lineNumber) throws LocalizedNumberException {
       String[] parts = line.split(";", -1);
        if (parts.length != 2) {
            throw new LocalizedNumberException(
                    "Строка " + lineNumber + ": неверный формат записи (ожидается 'локаль;число'): " + line);
        }

        String localeStr = parts[0].trim();
        String numberStr = parts[1].trim();

        if (localeStr.isEmpty()) {
            throw new LocalizedNumberException("Строка " + lineNumber + ": отсутствует указание локали");
        }
        if (numberStr.isEmpty()) {
            throw new LocalizedNumberException("Строка " + lineNumber + ": отсутствует значение числа");
        }

        Locale locale = parseLocale(localeStr, lineNumber);
        return parseLocalizedDouble(numberStr, locale, lineNumber);
    }

    private Locale parseLocale(String localeStr, int lineNumber) throws LocalizedNumberException {

        String normalizedTag = localeStr.replace('_', '-');
        Locale locale = Locale.forLanguageTag(normalizedTag);

        if (locale.getLanguage().isEmpty()
                || !AVAILABLE_LOCALE_TAGS.contains(locale.toLanguageTag().toLowerCase(Locale.ROOT))) {
            throw new LocalizedNumberException(
                    "Строка " + lineNumber + ": некорректная или неизвестная локаль '" + localeStr + "'");
        }
        return locale;
    }

   private double parseLocalizedDouble(String numberStr, Locale locale, int lineNumber)
            throws LocalizedNumberException {

        NumberFormat numberFormat = NumberFormat.getNumberInstance(locale);
        if (numberFormat instanceof DecimalFormat decimalFormat) {
            decimalFormat.setParseBigDecimal(true);
        }

        ParsePosition pos = new ParsePosition(0);
        Number parsed = numberFormat.parse(numberStr, pos);

        if (parsed == null || pos.getErrorIndex() != -1 || pos.getIndex() != numberStr.length()) {
            throw new LocalizedNumberException(
                    "Строка " + lineNumber + ": значение '" + numberStr
                            + "' не является корректным числом для локали " + locale.toLanguageTag());
        }

        double value;
        if (parsed instanceof BigDecimal bd) {
            if (bd.abs().compareTo(MAX_DOUBLE) > 0) {
                throw new LocalizedNumberException(
                        "Строка " + lineNumber + ": число '" + numberStr
                                + "' выходит за пределы допустимых значений double");
            }
            value = bd.doubleValue();
        } else {
            value = parsed.doubleValue();
        }

        if (Double.isInfinite(value) || Double.isNaN(value)) {
            throw new LocalizedNumberException(
                    "Строка " + lineNumber + ": недопустимое числовое значение (Infinity/NaN): " + numberStr);
        }

        return value;
    }
}