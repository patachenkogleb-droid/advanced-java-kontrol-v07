package domain;


import exception.AppException;
import java.util.Arrays;

public class Order {
    private final String id;
    private final OrderItem[] items;
    private final String customerEmail;
    private String status;

    public Order(String id, OrderItem[] items, String customerEmail) {
        this.id = id;
        this.items = Arrays.copyOf(items, items.length);
        this.customerEmail = customerEmail;
        this.status = "CREATED";
    }

    public String getId() {
        return id;
    }

    public OrderItem[] getItems() {
        return Arrays.copyOf(items, items.length);
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void returnOrder() {
        if (!"DELIVERED".equals(this.status)) {
            throw new AppException("Order must be DELIVERED");
        }
        this.status = "RETURNED";
    }
}