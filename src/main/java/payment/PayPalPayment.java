package payment;

import exception.PaymentException;

public class PayPalPayment implements PaymentMethod {
    @Override
    public void pay(double amount) {
        if (amount < 100) {
            throw new PaymentException("Below minimum");
        }
    }
}