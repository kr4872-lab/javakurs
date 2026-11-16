package taxes;

public abstract class Tax {
    private final String name;
    private final double income;
    private final double rate;

    public Tax(String name, double income, double rate) {
        this.name = name;
        this.income = income;
        this.rate = rate;
    }

    public String getName() {
        return name;
    }

    public double getIncome() {
        return income;
    }

    public double calculate() {
        return Math.round(income * rate * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return name + ": налог = " + calculate();
    }
}
