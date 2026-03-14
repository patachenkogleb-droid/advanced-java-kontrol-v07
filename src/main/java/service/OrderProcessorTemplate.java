package service;

import domain.Order;
import domain.OrderItem;
import exception.AppException;
import exception.InfrastructureException;
import exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import payment.PaymentMethod;

public abstract class OrderProcessorTemplate {
    private static final Logger log = LoggerFactory.getLogger(OrderProcessorTemplate.class);
    private final OrderRepository orderRepository;

    public OrderProcessorTemplate(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public final void process(String orderId, PaymentMethod paymentMethod) throws InfrastructureException {
        try {
            log.info("Process start: {}", orderId);
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new AppException("Not found"));

            validate(order);
            fraudCheck(order);
            double total = calculateTotal(order);
            processPayment(total, paymentMethod);
            completeOrder(order);

            orderRepository.save(order);
            log.info("Process success: {}", orderId);
        } catch (AppException e) {
            log.warn("Business error: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Infra error", e);
            throw new InfrastructureException("Failed", e);
        }
    }

    private void validate(Order order) {
        for (OrderItem item : order.getItems()) {
            if (item.getQuantity() < 1 || item.getQuantity() > 5) {
                throw new ValidationException("Invalid quantity");
            }
        }
        order.setStatus("VALIDATED");
    }

    protected abstract void fraudCheck(Order order);

    private double calculateTotal(Order order) {
        double sum = 0;
        for (OrderItem item : order.getItems()) {
            sum += item.getPrice() * item.getQuantity();
        }
        if (sum >= 20000) {
            sum = sum * 0.90;
        }
        return sum;
    }

    private void processPayment(double total, PaymentMethod paymentMethod) {
        paymentMethod.pay(total);
    }

    private void completeOrder(Order order) {
        order.setStatus("PAID");
    }
}