package com.paimai.auction.service;

import com.paimai.auction.entity.Bid;
import com.paimai.auction.entity.Item;
import com.paimai.auction.entity.Item.AuctionStatus;
import com.paimai.auction.entity.Order;
import com.paimai.auction.entity.Order.OrderStatus;
import com.paimai.auction.repository.BidRepository;
import com.paimai.auction.repository.ItemRepository;
import com.paimai.auction.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private BidRepository bidRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    public Optional<Order> getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }
    
    public List<Order> getOrdersByBuyerId(Long buyerId) {
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId);
    }
    
    public List<Order> getOrdersBySellerId(Long sellerId) {
        return orderRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }
    
    public Order createOrderFromAuction(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));
        
        if (item.getStatus() != AuctionStatus.ENDED) {
            throw new RuntimeException("Auction has not ended yet");
        }
        
        if (item.getHighestBidderId() == null) {
            throw new RuntimeException("No bids were placed for this item");
        }
        
        Optional<Order> existingOrder = orderRepository.findByItemId(itemId);
        if (existingOrder.isPresent()) {
            throw new RuntimeException("Order already exists for this auction");
        }
        
        List<Bid> winningBids = bidRepository.findWinningBidsForItem(itemId, Bid.BidStatus.ACTIVE);
        if (winningBids.isEmpty()) {
            throw new RuntimeException("No winning bid found");
        }
        
        Bid winningBid = winningBids.get(0);
        
        Order order = new Order();
        order.setItem(item);
        order.setWinningBid(winningBid);
        order.setBuyerId(winningBid.getBidderId());
        order.setSellerId(item.getSellerId());
        order.setTotalAmount(winningBid.getBidAmount());
        order.setStatus(OrderStatus.PENDING);
        
        Order savedOrder = orderRepository.save(order);
        
        item.setStatus(AuctionStatus.SOLD);
        itemRepository.save(item);
        
        winningBid.setStatus(Bid.BidStatus.WON);
        bidRepository.save(winningBid);
        
        notifyOrderCreated(savedOrder);
        
        return savedOrder;
    }
    
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    order.setStatus(status);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    public Order confirmPayment(Long orderId) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    if (order.getStatus() != OrderStatus.PENDING) {
                        throw new RuntimeException("Order is not pending payment");
                    }
                    order.setStatus(OrderStatus.PAID);
                    order.setPaidAt(java.time.LocalDateTime.now());
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    public Order completeOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    if (order.getStatus() != OrderStatus.SHIPPED && order.getStatus() != OrderStatus.PAID) {
                        throw new RuntimeException("Order cannot be completed in current status");
                    }
                    order.setStatus(OrderStatus.COMPLETED);
                    order.setCompletedAt(java.time.LocalDateTime.now());
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    public Order cancelOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .map(order -> {
                    if (order.getStatus() == OrderStatus.COMPLETED) {
                        throw new RuntimeException("Completed orders cannot be cancelled");
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    return orderRepository.save(order);
                })
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    private void notifyOrderCreated(Order order) {
        Map<String, Object> message = new HashMap<>();
        message.put("orderId", order.getId());
        message.put("orderNo", order.getOrderNo());
        message.put("itemId", order.getItemId());
        message.put("buyerId", order.getBuyerId());
        message.put("sellerId", order.getSellerId());
        message.put("totalAmount", order.getTotalAmount());
        message.put("status", order.getStatus());
        message.put("createdAt", order.getCreatedAt());
        
        messagingTemplate.convertAndSend("/topic/orders/buyer/" + order.getBuyerId(), message);
        messagingTemplate.convertAndSend("/topic/orders/seller/" + order.getSellerId(), message);
    }
}
