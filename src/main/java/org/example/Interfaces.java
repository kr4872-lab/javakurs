package org.example;

interface Subscriber {
    void signContract(String name);
    void openAccount(String number);
    void editAccount(String newName);
    String getInfo();
    String checkBalance();
    void showDetails();
    void changeTariff(String newTariff);
    void changeOperator(String newOperator);
    void topUp(double amount);
    void closeAccount();
}

interface InternetSubscriber extends Subscriber {
    void addExtraTraffic(int mb);
}

interface CorporateSubscriber extends Subscriber {
    void addEmployee(String employeeNumber);
}