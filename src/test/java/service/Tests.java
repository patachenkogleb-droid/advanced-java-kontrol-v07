package service;

import domain.Order;
import domain.OrderItem;
import exception.AppException;
import exception.FraudCheckFailedException;
import exception.InfrastructureException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import payment.BankTransferPayment;
import payment.CardPayment;
import payment.PayPalPayment;

import static org.junit.jupiter.api.Assertions.*;

class Tests {

    InMemoryOrderRepository repo = new InMemoryOrderRepository();
    StandardOrderProcessor proc = new StandardOrderProcessor(repo);

    @Test
    void test1() throws InfrastructureException {
        Order o = new Order("1", new OrderItem[]{new OrderItem("x", 100, 1)}, "1@1.com");
        repo.save(o);
        proc.process("1", new CardPayment());
        assertEquals("PAID", o.getStatus());
    }

    @Test
    void test2() {
        Order o = new Order("2", new OrderItem[]{new OrderItem("x", 100, 1)}, "fraud@test.com");
        repo.save(o);
        assertThrows(FraudCheckFailedException.class, () -> proc.process("2", new CardPayment()));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6})
    void test3(int q) {
        Order o = new Order("3", new OrderItem[]{new OrderItem("x", 100, q)}, "1@1.com");
        repo.save(o);
        assertThrows(AppException.class, () -> proc.process("3", new CardPayment()));
    }

    @Test
    void test4() {
        Order o = new Order("4", new OrderItem[]{new OrderItem("x", 25000, 1)}, "1@1.com");
        repo.save(o);
        assertThrows(AppException.class, () -> proc.process("4", new CardPayment()));
    }

    @Test
    void test5() {
        Order o = new Order("5", new OrderItem[]{new OrderItem("x", 50, 1)}, "1@1.com");
        repo.save(o);
        assertThrows(AppException.class, () -> proc.process("5", new PayPalPayment()));
    }

    @Test
    void test6() throws InfrastructureException {
        Order o = new Order("6", new OrderItem[]{new OrderItem("x", 25000, 1)}, "1@1.com");
        repo.save(o);
        BankTransferPayment p = new BankTransferPayment();
        proc.process("6", p);
        assertEquals(225.0, p.getCommission());
    }

    @Test
    void test7() {
        Order o = new Order("7", new OrderItem[]{new OrderItem("x", 100, 1)}, "1@1.com");
        o.setStatus("DELIVERED");
        o.returnOrder();
        assertEquals("RETURNED", o.getStatus());
    }

    @Test
    void test8() {
        Order o = new Order("8", new OrderItem[]{new OrderItem("x", 100, 1)}, "1@1.com");
        assertThrows(AppException.class, o::returnOrder);
    }

    @Test
    void test9() {
        assertThrows(AppException.class, () -> proc.process("9", new CardPayment()));
    }

    @Test
    void test10() {
        Order o = new Order("10", new OrderItem[]{new OrderItem("x", 100, 1)}, "1@1.com");
        assertEquals("CREATED", o.getStatus());
        assertEquals("10", o.getId());
        assertEquals("1@1.com", o.getCustomerEmail());
    }
}