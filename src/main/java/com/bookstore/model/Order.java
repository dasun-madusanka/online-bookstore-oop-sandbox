package com.bookstore.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * COMPOSITION: Order strictly owns List<OrderItem>.
 * CascadeType.ALL + orphanRemoval = true enforces that if the Order
 * is deleted, all its OrderItems are automatically deleted (strong ownership).
 * OrderItems cannot exist without their parent Order.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * COMPOSITION: CascadeType.ALL ensures all OrderItems are persisted,
     * updated, and DELETED with the Order.
     * orphanRemoval = true ensures that if an OrderItem is removed from
     * this list, it is automatically deleted from the database.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Column(name = "shipping_address")
    private String shippingAddress;

    // --- Constructors ---
    public Order() {
        this.orderDate = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.totalAmount = BigDecimal.ZERO;
    }

    public Order(Customer customer, String shippingAddress) {
        this();
        this.customer = customer;
        this.shippingAddress = shippingAddress;
    }

    // --- Composition Management Methods ---
    /**
     * Adds an OrderItem to this Order. The OrderItem only exists as part of this Order.
     */
    public void addOrderItem(OrderItem item) {
        if (item != null) {
            item.setOrder(this);
            this.orderItems.add(item);
            recalculateTotal();
        }
    }

    /**
     * Removes an OrderItem. Because orphanRemoval=true, the removed item
     * will be deleted from the DB — enforcing the Composition contract.
     */
    public void removeOrderItem(OrderItem item) {
        if (this.orderItems.remove(item)) {
            item.setOrder(null);
            recalculateTotal();
        }
    }

    /** Recalculates total based on current OrderItems — internal consistency method. */
    public void recalculateTotal() {
        this.totalAmount = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
        recalculateTotal();
    }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    @Override
    public String toString() {
        return "Order{id=" + id + ", status=" + status + ", total=" + totalAmount + ", items=" + orderItems.size() + "}";
    }
}