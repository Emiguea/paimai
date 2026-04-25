package com.paimai.auction.service;

import com.paimai.auction.entity.Order;
import com.paimai.auction.entity.Order.OrderStatus;
import com.paimai.auction.entity.Payment;
import com.paimai.auction.entity.Payment.PaymentStatus;
import com.paimai.auction.repository.OrderRepository;
import com.paimai.auction.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public Optional<Payment> getPaymentByPaymentNo(String paymentNo) {
        return paymentRepository.findByPaymentNo(paymentNo);
    }
    
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
    
    public Payment createPayment(Long orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Order is not pending payment");
        }
        
        Optional<Payment> existingPayment = paymentRepository.findByOrderIdAndStatus(orderId, PaymentStatus.PENDING);
        if (existingPayment.isPresent()) {
            throw new RuntimeException("Payment already exists for this order");
        }
        
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.PENDING);
        
        return paymentRepository.save(payment);
    }
    
    public Payment processPaymentSuccess(Long paymentId, String transactionId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    if (payment.getStatus() != PaymentStatus.PENDING) {
                        throw new RuntimeException("Payment is not pending");
                    }
                    
                    payment.setStatus(PaymentStatus.SUCCESS);
                    payment.setTransactionId(transactionId);
                    payment.setPaidAt(LocalDateTime.now());
                    Payment savedPayment = paymentRepository.save(payment);
                    
                    Order order = payment.getOrder();
                    order.setStatus(OrderStatus.PAID);
                    order.setPaidAt(LocalDateTime.now());
                    orderRepository.save(order);
                    
                    notifyPaymentSuccess(savedPayment, order);
                    
                    return savedPayment;
                })
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
    }
    
    public Payment processPaymentFailed(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    payment.setStatus(PaymentStatus.FAILED);
                    return paymentRepository.save(payment);
                })
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
    }
    
    public Payment refundPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    if (payment.getStatus() != PaymentStatus.SUCCESS) {
                        throw new RuntimeException("Only successful payments can be refunded");
                    }
                    
                    payment.setStatus(PaymentStatus.REFUNDED);
                    Payment savedPayment = paymentRepository.save(payment);
                    
                    Order order = payment.getOrder();
                    order.setStatus(OrderStatus.REFUNDED);
                    orderRepository.save(order);
                    
                    return savedPayment;
                })
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
    }
    
    public Payment cancelPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .map(payment -> {
                    if (payment.getStatus() != PaymentStatus.PENDING) {
                        throw new RuntimeException("Only pending payments can be cancelled");
                    }
                    payment.setStatus(PaymentStatus.CANCELLED);
                    return paymentRepository.save(payment);
                })
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + paymentId));
    }
    
    private void notifyPaymentSuccess(Payment payment, Order order) {
        Map<String, Object> message = new HashMap<>();
        message.put("paymentId", payment.getId());
        message.put("paymentNo", payment.getPaymentNo());
        message.put("orderId", payment.getOrderId());
        message.put("amount", payment.getAmount());
        message.put("status", payment.getStatus());
        message.put("paidAt", payment.getPaidAt());
        message.put("transactionId", payment.getTransactionId());
        
        messagingTemplate.convertAndSend("/topic/payments/" + payment.getId(), message);
        messagingTemplate.convertAndSend("/topic/payments/order/" + payment.getOrderId(), message);
    }
}
