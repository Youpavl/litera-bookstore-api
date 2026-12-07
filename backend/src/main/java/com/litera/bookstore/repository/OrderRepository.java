package com.litera.bookstore.repository;

import com.litera.bookstore.entity.Order;
import com.litera.bookstore.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserEmailIgnoreCase(String email, Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}
