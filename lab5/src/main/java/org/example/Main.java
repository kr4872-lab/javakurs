
package org.example;

public class Main {
    public static void main(String[] args) {

        Payment payment = new Payment();

        payment.addProduct("Ноутбук", 75000);
        payment.addProduct("Мышь", 1500);
        payment.addProduct("Клавиатура", 3000);

        payment.sortProducts();

        System.out.println("Список товаров:");
        payment.printProducts();

        System.out.println("Общая стоимость покупки: "
                + payment.calculateTotal() + " руб.");
    }
}
