package org.example;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LabTasksTest {

    @Test
    void testTask2_Anagrams() {
        assertTrue(LabTasks.CUSTOM_ANAGRAM.check("listen", "silent"));
        assertFalse(LabTasks.CUSTOM_ANAGRAM.check("apple", "pale"));

        assertTrue(LabTasks.BUILTIN_ANAGRAM.test("Tom Marvolo Riddle", "I am Lord Voldemort"));
        assertFalse(LabTasks.BUILTIN_ANAGRAM.test("hello", "world"));
    }

    @Test
    void testTask15_Points() {
        List<LabTasks.Point> points = List.of(
                new LabTasks.Point(3, 4),
                new LabTasks.Point(0, 1),
                new LabTasks.Point(2, 2)
        );

        List<LabTasks.Point> sortedCustom = LabTasks.CUSTOM_SORTER.sort(points);
        assertEquals("(0:1) (2:2) (3:4)", LabTasks.formatPoints(sortedCustom));

        List<LabTasks.Point> sortedBuiltin = LabTasks.BUILTIN_SORTER.apply(points);
        assertIterableEquals(sortedCustom, sortedBuiltin);
    }

    @Test
    void testTask28_TimeConversion() {
        assertEquals("14:30", LabTasks.CUSTOM_TIME.convert("02:30 PM"));
        assertEquals("00:15", LabTasks.CUSTOM_TIME.convert("12:15 AM"));

        assertEquals("12:00", LabTasks.BUILTIN_TIME.apply("12:00 PM"));
        assertEquals("09:05", LabTasks.BUILTIN_TIME.apply("9:05 AM"));

        assertThrows(IllegalArgumentException.class, () -> LabTasks.BUILTIN_TIME.apply("Invalid Time"));
    }
}