package com.example.supermarket.orders.repository;

import com.example.supermarket.orders.model.CustomerOrder;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<CustomerOrder, Integer> {
    List<CustomerOrder> findByUserIdOrderByCreatedAtDesc(Integer userId);
    Optional<CustomerOrder> findByIdAndUserId(Integer id, Integer userId);
}
