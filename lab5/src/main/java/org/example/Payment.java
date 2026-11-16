package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

public class Payment {

    private List<Product> products = new ArrayList<>();

    public class Product {
        private String name;
        private double price;

        public Product(String name, double price) {
            this.name = name;
            this.price = price;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }
    }

    public void sortProducts() {
        products.sort(new Comparator<Product>() {
            @Override
            public int compare(Product p1, Product p2) {
                return Double.compare(p1.getPrice(), p2.getPrice());
            }
        });
    }

    public void addProduct(String name, double price) {
        Product product = new Product(name, price);
        products.add(product);
    }

    public double calculateTotal() {
        double total = 0;

        for (Product product : products) {
            total += product.getPrice();
        }

        return total;
    }

    public void printProducts() {
        for (Product product : products) {
            System.out.println(product.getName() + " — "
                    + product.getPrice() + " руб.");
        }
    }
}
