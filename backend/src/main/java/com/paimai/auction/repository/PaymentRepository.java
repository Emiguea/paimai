package com.paimai.auction.repository;

import com.paimai.auction.entity.Payment;
import com.paimai.auction.entity.Payment.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByPaymentNo(String paymentNo);
    
    List<Payment> findByOrderId(Long orderId);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    Optional<Payment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);
}
