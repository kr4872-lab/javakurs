package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SubscriberTest {

    private CorporateSubscriberImpl subscriber;

    @BeforeEach
    void setUp() {
        subscriber = new CorporateSubscriberImpl();
        subscriber.signContract("Тестовый Абонент");
        subscriber.openAccount("12345");
    }

    @Test
    void testTopUpAndCheckBalance() {
        subscriber.topUp(50.0);
        assertEquals("50.0", subscriber.checkBalance());
    }

    @Test
    void testEditAccount() {
        subscriber.editAccount("Новое Имя");
        assertTrue(subscriber.getInfo().contains("Новое Имя"));
    }

    @Test
    void testChangeTariff() {
        subscriber.changeTariff("СУПЕР-ПЛЮС");
        assertTrue(subscriber.getInfo().contains("СУПЕР-ПЛЮС"));
    }
}