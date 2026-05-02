package com.bookstore.repository;

import com.bookstore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Order persistence.
 * Spring Data JPA provides the implementation at runtime.
 * The save(Order order) method is inherited from JpaRepository.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Required by the execution flow specification.
     * Inherited from JpaRepository — explicitly declared here for clarity.
     */
    Order save(Order order);

    List<Order> findByCustomerId(Long customerId);

    @Query("SELECT o FROM Order o WHERE o.customer.id = :customerId AND o.status = :status")
    List<Order> findByCustomerIdAndStatus(@Param("customerId") Long customerId,
                                          @Param("status") com.bookstore.model.OrderStatus status);
}