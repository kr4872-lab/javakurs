package taxes;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaxTest {
    @Test
    void salaryTaxIsThirteenPercent() {
        Tax tax = new SalaryTax("Зарплата", 100000);
        assertEquals(13000.0, tax.calculate(), 0.001);
    }

    @Test
    void negativeIncomeIsRejected() {
        TaxFactory factory = new TaxFactory();
        assertThrows(IllegalArgumentException.class,
                () -> factory.create("PRIMARY", "Зарплата", -10));
    }

    @Test
    void childBenefitCannotMakeTotalNegative() {
        TaxReport report = new TaxReport();
        report.setChildren(2);
        assertEquals(0.0, report.total(), 0.001);
    }

    @Test
    void taxesAreSortedByAmount() {
        TaxReport report = new TaxReport();
        report.add(new SalaryTax("Большая зарплата", 100000));
        report.add(new OtherTax("Маленький доход", 1000, 0.10));
        assertEquals("Маленький доход", report.sortedTaxes().get(0).getName());
    }
}
