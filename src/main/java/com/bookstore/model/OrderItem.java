package com.bookstore.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * COMPOSITION: OrderItem is a component part of Order.
 * It holds a reference back to its parent Order and cannot
 * meaningfully exist without one. Lifecycle is controlled by Order.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * COMPOSITION back-reference: OrderItem belongs to exactly one Order.
     * Its lifecycle is managed by the parent Order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // --- Constructors ---
    public OrderItem() {}

    public OrderItem(Book book, int quantity) {
        this.book = book;
        this.quantity = quantity;
        this.unitPrice = book.getPrice();
    }

    // --- Computed Field ---
    public BigDecimal getSubtotal() {
        if (unitPrice == null || quantity <= 0) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return "OrderItem{id=" + id + ", book=" + (book != null ? book.getTitle() : "null")
                + ", qty=" + quantity + ", unitPrice=" + unitPrice + ", subtotal=" + getSubtotal() + "}";
    }
}