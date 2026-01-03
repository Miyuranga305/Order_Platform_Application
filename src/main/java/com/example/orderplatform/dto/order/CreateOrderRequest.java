package com.example.orderplatform.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CreateOrderRequest {

    private Long customerId;

    private String customerName;
    private String customerEmail;
    private String customerPhone;

    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;

    // getters and setters
    public Long getCustomerId() { return customerId; }

    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }

    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }

    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }

    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public List<OrderItemRequest> getItems() { return items; }

    public void setItems(List<OrderItemRequest> items) { this.items = items; }
}
