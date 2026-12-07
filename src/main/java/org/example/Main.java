package org.example;

public class Main {
    public static void main(String[] args) {
        CorporateSubscriber sub = new CorporateSubscriberImpl();

        sub.signContract("Иванов Иван");
        sub.openAccount("+375291112233");
        sub.topUp(15.5);
        sub.checkBalance();
        sub.addEmployee("+375299998877");
    }
}