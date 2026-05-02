package com.bookstore.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * INHERITANCE: Customer extends the abstract User base class.
 * ASSOCIATION: Customer holds a reference to Order via placeOrder(),
 *              but does NOT own Order's lifecycle.
 */
@Entity
@Table(name = "customers")
public class Customer extends User {

    @Column(name = "shipping_address")
    private String shippingAddress;

    @Column(name = "phone_number")
    private String phoneNumber;

    // ASSOCIATION: Customer references Order but does not own its lifecycle.
    // Orders can exist independently of a Customer reference.
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orderHistory = new ArrayList<>();

    // --- Constructors ---
    public Customer() {}

    public Customer(String name, String email, String password, String shippingAddress, String phoneNumber) {
        super(name, email, password);
        this.shippingAddress = shippingAddress;
        this.phoneNumber = phoneNumber;
    }

    // --- ASSOCIATION: Method that takes an Order as a parameter ---
    /**
     * Association method: Customer is associated with an Order.
     * The Customer does not create or destroy the Order here — it merely references it.
     */
    public void placeOrder(Order order) {
        if (order != null) {
            order.setCustomer(this);
            this.orderHistory.add(order);
            System.out.println("Customer [" + getName() + "] has placed Order ID: " + order.getId());
        }
    }

    public void viewOrderHistory() {
        System.out.println("Order history for Customer [" + getName() + "]:");
        orderHistory.forEach(o -> System.out.println("  - Order ID: " + o.getId() + ", Total: $" + o.getTotalAmount()));
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    // --- Getters & Setters ---
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public List<Order> getOrderHistory() { return orderHistory; }
    public void setOrderHistory(List<Order> orderHistory) { this.orderHistory = orderHistory; }
}