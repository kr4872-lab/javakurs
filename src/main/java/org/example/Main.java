package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.exception.LocalizedNumberException;
import org.example.model.CalculationResult;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        Path filePath = Path.of("numbers.txt");
        NumberFileProcessor processor = new NumberFileProcessor();

        try {
            CalculationResult result = processor.processFile(filePath);
            System.out.println("Прочитанные числа: " + result.numbers());
            System.out.printf("Сумма: %.4f%n", result.sum());
            System.out.printf("Среднее значение: %.4f%n", result.average());

        } catch (NoSuchFileException e) {
            LOG.error("Файл не найден по пути: {}", e.getFile(), e);
        } catch (AccessDeniedException e) {
            LOG.error("Нет прав доступа к файлу: {}", e.getFile(), e);
        } catch (IOException e) {
            LOG.error("Ошибка ввода-вывода при чтении файла: {}", filePath, e);
        } catch (LocalizedNumberException e) {
            LOG.error("Ошибка данных в файле: {}", e.getMessage());
        } catch (OutOfMemoryError e) {
            LOG.fatal("Критическая ошибка: нехватка оперативной памяти при обработке файла", e);
        } catch (Exception e) {
            LOG.error("Непредвиденная ошибка выполнения программы", e);
        }
    }
}