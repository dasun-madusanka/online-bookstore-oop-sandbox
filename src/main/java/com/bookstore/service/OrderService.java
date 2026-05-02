package com.bookstore.service;

import com.bookstore.model.*;
import com.bookstore.repository.CustomerRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final PaymentGateway paymentGateway;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.paymentGateway = paymentGateway;
    }

    /**
     * EXECUTION FLOW (Step 2):
     * Called by OrderController.checkout().
     * 1. Builds the Order with its composed OrderItems.
     * 2. Calls PaymentGateway.chargeCreditCard().
     * 3. If payment succeeds → calls OrderRepository.save().
     * 4. If payment fails → marks order as PAYMENT_FAILED and returns it.
     *
     * @param customerId the ID of the customer placing the order
     * @param cartItems  the list of Book objects in the customer's cart
     * @return the processed Order entity
     */
    public Order processOrder(Long customerId, List<Book> cartItems) {
        System.out.println("[OrderService] processOrder() called for customerId=" + customerId);

        // --- Step 1: Resolve customer ---
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        // --- Step 2: Build Order (Composition — Order creates and owns its OrderItems) ---
        Order order = new Order(customer, customer.getShippingAddress());

        for (Book book : cartItems) {
            // Each OrderItem is instantiated here and added to the Order.
            // The Order controls the OrderItem lifecycle (Composition).
            OrderItem item = new OrderItem(book, 1);
            order.addOrderItem(item);
        }

        order.recalculateTotal();
        order.setStatus(OrderStatus.PAYMENT_PROCESSING);

        System.out.println("[OrderService] Order built. Total: $" + order.getTotalAmount());

        // --- Step 3: Call PaymentGateway.chargeCreditCard() ---
        boolean paymentSuccess = paymentGateway.chargeCreditCard(order.getTotalAmount().doubleValue());

        // --- Step 4: Conditionally call OrderRepository.save() ---
        if (paymentSuccess) {
            order.setStatus(OrderStatus.CONFIRMED);
            // ASSOCIATION: Customer is associated with this Order
            customer.placeOrder(order);
            Order savedOrder = orderRepository.save(order);
            System.out.println("[OrderService] Order saved successfully. Order ID: " + savedOrder.getId());
            return savedOrder;
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            Order savedOrder = orderRepository.save(order);
            System.out.println("[OrderService] Payment failed. Order ID: " + savedOrder.getId() + " marked as PAYMENT_FAILED.");
            return savedOrder;
        }
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
}