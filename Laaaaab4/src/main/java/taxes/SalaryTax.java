package taxes;

public class SalaryTax extends Tax {
    public SalaryTax(String name, double income) {
        super(name, income, 0.13);
    }
}