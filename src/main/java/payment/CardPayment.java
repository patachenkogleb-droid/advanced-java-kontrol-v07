package payment;

import exception.PaymentException;

public class CardPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        if (amount > 20000) {
            throw new PaymentException("Limit exceeded");
        }
    }
}