package payment;

public class BankTransferPayment implements PaymentMethod {
    private double commission;

    @Override
    public void pay(double amount) {
        this.commission = amount * 0.01;
    }

    public double getCommission() {
        return commission;
    }
}