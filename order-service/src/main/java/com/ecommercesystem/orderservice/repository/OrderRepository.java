package com.ecommercesystem.orderservice.repository;

import com.ecommercesystem.orderservice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;



public interface OrderRepository extends JpaRepository<Order,Long> {

}
