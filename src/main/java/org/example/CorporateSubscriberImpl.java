package org.example;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CorporateSubscriberImpl implements CorporateSubscriber {

    private static final Logger LOG = LogManager.getLogger(CorporateSubscriberImpl.class);

    private String name;
    private String number;
    private double balance = 0.0;
    private String tariff = "СТАНДАРТ";
    private boolean isActive = false;

    @Override
    public void signContract(String name) {
        this.name = name;
        LOG.info("ОФОРМЛЕН ДОГОВОР ДЛЯ: " + name.toUpperCase());
    }

    @Override
    public void openAccount(String number) {
        this.number = number;
        this.isActive = true;
        LOG.info("ОТКРЫТ СЧЕТ И НОМЕР: " + number);
    }

    @Override
    public void editAccount(String newName) {
        this.name = newName;
        LOG.info("УЧЕТНАЯ ЗАПИСЬ ОТРЕДАКТИРОВАНА. НОВОЕ ИМЯ: " + newName.toUpperCase());
    }

    @Override
    public String getInfo() {
        String info = "НОМЕР: " + number + ", ИМЯ: " + name + ", ТАРИФ: " + tariff;
        LOG.info("ЗАПРОШЕНА ИНФОРМАЦИЯ: " + info);
        return info;
    }

    @Override
    public String checkBalance() {
        LOG.info("ПРОВЕРКА БАЛАНСА. ТЕКУЩИЙ БАЛАНС: " + balance);
        return String.valueOf(balance);
    }

    @Override
    public void showDetails() {
        LOG.info("ДЕТАЛИЗАЦИЯ И ИНФОРМАЦИЯ О ПЛАТЕЖАХ ВЫВЕДЕНА НА ЭКРАН");
    }

    @Override
    public void changeTariff(String newTariff) {
        this.tariff = newTariff;
        LOG.info("ТАРИФНЫЙ ПЛАН ИЗМЕНЕН НА: " + newTariff.toUpperCase());
    }

    @Override
    public void changeOperator(String newOperator) {
        LOG.info("ОПЕРАТОР УСПЕШНО СМЕНЕН НА: " + newOperator.toUpperCase());
    }

    @Override
    public void topUp(double amount) {
        this.balance += amount;
        LOG.info("СЧЕТ ПОПОЛНЕН НА: " + amount + ". ТЕКУЩИЙ БАЛАНС: " + this.balance);
    }

    @Override
    public void closeAccount() {
        this.isActive = false;
        this.number = null;
        LOG.info("СЧЕТ И НОМЕР ЗАКРЫТЫ");
    }

    @Override
    public void addEmployee(String employeeNumber) {
        LOG.info("СОТРУДНИК С НОМЕРОМ " + employeeNumber + " ДОБАВЛЕН В КОРПОРАТИВНУЮ ГРУППУ");
    }
}