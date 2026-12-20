package org.example.model;

import java.util.List;

public record CalculationResult(List<Double> numbers, double sum, double average) {
    public CalculationResult {
        numbers = List.copyOf(numbers);
    }
}