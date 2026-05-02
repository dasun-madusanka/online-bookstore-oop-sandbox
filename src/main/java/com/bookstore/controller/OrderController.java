package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.model.Order;
import com.bookstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * EXECUTION FLOW (Step 1 — Entry Point):
     * Receives the checkout request and delegates to OrderService.processOrder().
     *
     * POST /api/orders/checkout?customerId=1
     * Body: [ { Book JSON }, { Book JSON }, ... ]
     *
     * @param customerId the ID of the customer checking out
     * @param cartItems  the list of Book objects from the request body
     * @return a human-readable String summarizing the checkout result
     */
    @PostMapping("/checkout")
    public String checkout(@RequestParam Long customerId,
                           @RequestBody List<Book> cartItems) {

        System.out.println("[OrderController] checkout() called. CustomerId=" + customerId
                + ", Cart size=" + cartItems.size());

        // --- Delegates to OrderService.processOrder() ---
        Order processedOrder = orderService.processOrder(customerId, cartItems);

        String result = "Checkout complete. Order ID: " + processedOrder.getId()
                + " | Status: " + processedOrder.getStatus()
                + " | Total: $" + processedOrder.getTotalAmount();

        System.out.println("[OrderController] " + result);
        return result;
    }

    /**
     * GET /api/orders/{orderId}
     * Retrieves a single order by ID.
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    /**
     * GET /api/orders/customer/{customerId}
     * Retrieves all orders for a given customer.
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable Long customerId) {
        List<Order> orders = orderService.getOrdersByCustomer(customerId);
        return ResponseEntity.ok(orders);
    }

    /**
     * Global exception handler for this controller.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + ex.getMessage());
    }
}