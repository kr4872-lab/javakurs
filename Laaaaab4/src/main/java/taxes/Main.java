package taxes;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        TaxFactory factory = new TaxFactory();
        TaxReport report = new TaxReport();
        Path file = Path.of("data/taxes.txt");

        try {
            int lineNumber = 0;
            for (String line : Files.readAllLines(file)) {
                lineNumber++;
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length != 3) {
                    logger.warn("Строка {} пропущена: неверный формат", lineNumber);
                    continue;
                }

                try {
                    String type = parts[0].trim();
                    String name = parts[1].trim();
                    double amount = Double.parseDouble(parts[2].trim());

                    if (type.equals("CHILDREN")) {
                        report.setChildren((int) amount);
                        logger.info("Количество детей: {}", (int) amount);
                    } else {
                        report.add(factory.create(type, name, amount));
                        logger.debug("Добавлен доход: {}", name);
                    }
                } catch (IllegalArgumentException e) {
                    logger.warn("Строка {} пропущена: {}", lineNumber, e.getMessage());
                }
            }
        } catch (IOException e) {
            logger.error("Не удалось прочитать файл {}", file, e);
            System.out.println("Не удалось прочитать data/taxes.txt");
            return;
        }

        System.out.println(" НАЛОГОВЫЕ ВЫПЛАТЫ ");
        for (Tax tax : report.getTaxes()) {
            System.out.println(tax);
        }

        System.out.printf("%nНалог до льготы: %.2f%n", report.totalBeforeBenefit());
        System.out.printf("Льгота на детей: %.2f%n", report.childBenefit());
        System.out.printf("Общая сумма налога: %.2f%n", report.total());

        System.out.println("\nСОРТИРОВКА ПО СУММЕ НАЛОГА ");
        for (Tax tax : report.sortedTaxes()) {
            System.out.println(tax);
        }

        logger.info("Отчёт сформирован. Общая сумма налога: {}", report.total());
    }
}
