package com.paimai.auction.scheduler;

import com.paimai.auction.entity.Item;
import com.paimai.auction.service.ItemService;
import com.paimai.auction.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AuctionScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(AuctionScheduler.class);
    
    @Autowired
    private ItemService itemService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Scheduled(fixedRate = 10000)
    public void checkAndStartAuctions() {
        logger.debug("Checking for auctions to start at {}", LocalDateTime.now());
        
        List<Item> itemsToStart = itemService.getItemsToStart();
        
        for (Item item : itemsToStart) {
            try {
                itemService.startAuction(item.getId());
                logger.info("Auction started for item: {} (id: {})", item.getName(), item.getId());
                notifyAuctionStarted(item);
            } catch (Exception e) {
                logger.error("Failed to start auction for item: {} (id: {})", item.getName(), item.getId(), e);
            }
        }
    }
    
    @Scheduled(fixedRate = 5000)
    public void checkAndEndAuctions() {
        logger.debug("Checking for auctions to end at {}", LocalDateTime.now());
        
        List<Item> itemsToEnd = itemService.getItemsToEnd();
        
        for (Item item : itemsToEnd) {
            try {
                itemService.endAuction(item.getId());
                logger.info("Auction ended for item: {} (id: {})", item.getName(), item.getId());
                
                if (item.getHighestBidderId() != null) {
                    try {
                        orderService.createOrderFromAuction(item.getId());
                        logger.info("Order created for item: {} (id: {})", item.getName(), item.getId());
                    } catch (Exception e) {
                        logger.error("Failed to create order for item: {} (id: {})", item.getName(), item.getId(), e);
                    }
                }
                
                notifyAuctionEnded(item);
            } catch (Exception e) {
                logger.error("Failed to end auction for item: {} (id: {})", item.getName(), item.getId(), e);
            }
        }
    }
    
    @Scheduled(fixedRate = 1000)
    public void broadcastAuctionTimers() {
        List<Item> ongoingItems = itemService.getOngoingItems();
        
        for (Item item : ongoingItems) {
            try {
                if (item.getEndTime() != null) {
                    Map<String, Object> timerMessage = new HashMap<>();
                    timerMessage.put("itemId", item.getId());
                    timerMessage.put("endTime", item.getEndTime());
                    timerMessage.put("currentTime", LocalDateTime.now());
                    timerMessage.put("currentPrice", item.getCurrentPrice());
                    timerMessage.put("highestBidderId", item.getHighestBidderId());
                    
                    messagingTemplate.convertAndSend("/topic/auction/timer/" + item.getId(), timerMessage);
                }
            } catch (Exception e) {
                logger.error("Failed to broadcast timer for item: {}", item.getId(), e);
            }
        }
    }
    
    private void notifyAuctionStarted(Item item) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "AUCTION_STARTED");
        message.put("itemId", item.getId());
        message.put("itemName", item.getName());
        message.put("startTime", item.getStartTime());
        message.put("endTime", item.getEndTime());
        message.put("startPrice", item.getStartPrice());
        
        messagingTemplate.convertAndSend("/topic/auction/events", message);
        messagingTemplate.convertAndSend("/topic/auction/" + item.getId() + "/events", message);
    }
    
    private void notifyAuctionEnded(Item item) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "AUCTION_ENDED");
        message.put("itemId", item.getId());
        message.put("itemName", item.getName());
        message.put("endTime", item.getEndTime());
        message.put("finalPrice", item.getCurrentPrice());
        message.put("highestBidderId", item.getHighestBidderId());
        message.put("hasWinner", item.getHighestBidderId() != null);
        
        messagingTemplate.convertAndSend("/topic/auction/events", message);
        messagingTemplate.convertAndSend("/topic/auction/" + item.getId() + "/events", message);
    }
}
