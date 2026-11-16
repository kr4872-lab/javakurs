package taxes;

public class TaxFactory {

    public Tax create(String type, String name, double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Сумма не может быть отрицательной");
        }

        return switch (type) {
            case "PRIMARY" ->
                    new SalaryTax("Основное место работы: " + name, amount);
            case "ADDITIONAL" ->
                    new SalaryTax("Дополнительное место работы: " + name, amount);
            case "ROYALTY" ->
                    new OtherTax(name, amount, 0.15);
            case "SALE" ->
                    new OtherTax(name + " (налог с суммы сверх 100000)", Math.max(0, amount - 100000), 0.13);
            case "CASH_GIFT", "PROPERTY_GIFT" ->
                    new OtherTax(name + " (налог с суммы сверх 10000)", Math.max(0, amount - 10000), 0.13);
            case "FOREIGN" ->
                    new OtherTax(name, amount, 0.10);
            case "AID" ->
                    new OtherTax(name + " (налог с суммы сверх 20000)", Math.max(0, amount - 20000), 0.13);
            default ->
                    throw new IllegalArgumentException("Неизвестный тип: " + type);
        };
    }
}
