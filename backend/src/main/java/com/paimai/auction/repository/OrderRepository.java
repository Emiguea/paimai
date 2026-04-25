package com.paimai.auction.repository;

import com.paimai.auction.entity.Order;
import com.paimai.auction.entity.Order.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Optional<Order> findByOrderNo(String orderNo);
    
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    
    List<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    
    List<Order> findByStatus(OrderStatus status);
    
    Optional<Order> findByItemId(Long itemId);
}
