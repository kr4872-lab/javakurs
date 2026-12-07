package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public class LabTasks {
    private static final Logger LOG = LogManager.getLogger(LabTasks.class);
    //2:
    @FunctionalInterface
    public interface CustomAnagramChecker {
        boolean check(String w1, String w2);
    }

    public static boolean isAnagramLogic(String w1, String w2) {
        LOG.info("Проверка анаграмм для слов: '{}' и '{}'", w1, w2);
        if (w1 == null || w2 == null) return false;
        char[] c1 = w1.replaceAll("\\s", "").toLowerCase().toCharArray();
        char[] c2 = w2.replaceAll("\\s", "").toLowerCase().toCharArray();
        Arrays.sort(c1);
        Arrays.sort(c2);
        return Arrays.equals(c1, c2);
    }

    public static final CustomAnagramChecker CUSTOM_ANAGRAM = LabTasks::isAnagramLogic;
    public static final BiPredicate<String, String> BUILTIN_ANAGRAM = LabTasks::isAnagramLogic;


    //15:
    public record Point(int x, int y) {
        public double getDistance() {
            return Math.sqrt(x * x + y * y);
        }
        @Override
        public String toString() {
            return "(" + x + ":" + y + ")";
        }
    }

    @FunctionalInterface
    public interface CustomPointSorter {
        List<Point> sort(List<Point> points);
    }

    public static List<Point> sortPointsLogic(List<Point> points) {
        LOG.info("Сортировка {} точек по удаленности от центра", points.size());
        return points.stream()
                .sorted(Comparator.comparingDouble(Point::getDistance))
                .collect(Collectors.toList());
    }

    public static String formatPoints(List<Point> points) {
        return points.stream().map(Point::toString).collect(Collectors.joining(" "));
    }

    public static final CustomPointSorter CUSTOM_SORTER = LabTasks::sortPointsLogic;
    public static final UnaryOperator<List<Point>> BUILTIN_SORTER = LabTasks::sortPointsLogic;


    //28:
    @FunctionalInterface
    public interface CustomTimeConverter {
        String convert(String time12);
    }

    public static String convertTimeLogic(String time12) {
        LOG.info("Конвертация времени: {}", time12);
        try {
            LocalTime time = LocalTime.parse(time12.trim().toUpperCase(), DateTimeFormatter.ofPattern("h:mm a", Locale.US));
            return time.format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            LOG.error("Ошибка парсинга времени: {}", time12, e);
            throw new IllegalArgumentException("Неверный формат времени: " + time12);
        }
    }

    public static final CustomTimeConverter CUSTOM_TIME = LabTasks::convertTimeLogic;
    public static final Function<String, String> BUILTIN_TIME = LabTasks::convertTimeLogic;
}