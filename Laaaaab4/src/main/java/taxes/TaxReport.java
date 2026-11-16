package taxes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaxReport {
    private final List<Tax> taxes = new ArrayList<>();
    private int children;

    public void add(Tax tax) {
        taxes.add(tax);
    }

    public void setChildren(int children) {
        if (children < 0) {
            throw new IllegalArgumentException("Количество детей не может быть отрицательным");
        }
        this.children = children;
    }

    public double totalBeforeBenefit() {
        double sum = 0;
        for (Tax tax : taxes) {
            sum += tax.calculate();
        }
        return round(sum);
    }

    public double childBenefit() {
        return children * 1400.0;
    }

    public double total() {
        return round(Math.max(0, totalBeforeBenefit() - childBenefit()));
    }

    public List<Tax> sortedTaxes() {
        List<Tax> result = new ArrayList<>(taxes);
        result.sort(Comparator.comparingDouble(Tax::calculate));
        return result;
    }

    public List<Tax> getTaxes() {
        return new ArrayList<>(taxes);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
