package service;

import domain.Order;
import exception.FraudCheckFailedException;

public class StandardOrderProcessor extends OrderProcessorTemplate {
    public StandardOrderProcessor(OrderRepository orderRepository) {
        super(orderRepository);
    }

    @Override
    protected void fraudCheck(Order order) {
        if ("fraud@test.com".equals(order.getCustomerEmail())) {
            throw new FraudCheckFailedException("Fraud detected");
        }
    }
}