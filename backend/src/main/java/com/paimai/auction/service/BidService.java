package com.paimai.auction.service;

import com.paimai.auction.entity.Bid;
import com.paimai.auction.entity.Bid.BidStatus;
import com.paimai.auction.entity.Item;
import com.paimai.auction.entity.Item.AuctionStatus;
import com.paimai.auction.repository.BidRepository;
import com.paimai.auction.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class BidService {
    
    @Autowired
    private BidRepository bidRepository;
    
    @Autowired
    private ItemRepository itemRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public List<Bid> getBidsByItemId(Long itemId) {
        return bidRepository.findByItemIdOrderByBidTimeDesc(itemId);
    }
    
    public List<Bid> getBidsByBidderId(Long bidderId) {
        return bidRepository.findByBidderIdOrderByBidTimeDesc(bidderId);
    }
    
    public Optional<Bid> getHighestBidForItem(Long itemId) {
        List<Bid> highestBids = bidRepository.findWinningBidsForItem(itemId, BidStatus.ACTIVE);
        if (!highestBids.isEmpty()) {
            return Optional.of(highestBids.get(0));
        }
        return Optional.empty();
    }
    
    public Bid placeBid(Long itemId, Long bidderId, BigDecimal bidAmount) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));
        
        if (item.getStatus() != AuctionStatus.ONGOING) {
            throw new RuntimeException("Auction is not ongoing");
        }
        
        if (LocalDateTime.now().isAfter(item.getEndTime())) {
            throw new RuntimeException("Auction has already ended");
        }
        
        BigDecimal minRequiredBid = getMinimumBidAmount(item);
        
        if (bidAmount.compareTo(minRequiredBid) < 0) {
            throw new RuntimeException("Bid amount must be at least " + minRequiredBid);
        }
        
        if (item.getSellerId() != null && item.getSellerId().equals(bidderId)) {
            throw new RuntimeException("Seller cannot bid on their own item");
        }
        
        if (item.getHighestBidderId() != null && item.getHighestBidderId().equals(bidderId)) {
            throw new RuntimeException("You are already the highest bidder");
        }
        
        Optional<Bid> previousHighestBid = getHighestBidForItem(itemId);
        
        int bidCount = bidRepository.countByItemId(itemId);
        
        Bid bid = new Bid();
        bid.setItem(item);
        bid.setBidderId(bidderId);
        bid.setBidAmount(bidAmount);
        bid.setBidOrder(bidCount + 1);
        bid.setStatus(BidStatus.ACTIVE);
        
        Bid savedBid = bidRepository.save(bid);
        
        previousHighestBid.ifPresent(prevBid -> {
            prevBid.setStatus(BidStatus.OUTBID);
            bidRepository.save(prevBid);
        });
        
        item.setCurrentPrice(bidAmount);
        item.setHighestBidderId(bidderId);
        itemRepository.save(item);
        
        notifyBidUpdate(itemId, savedBid);
        
        return savedBid;
    }
    
    public Bid placeAutoBid(Long itemId, Long bidderId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + itemId));
        
        BigDecimal autoBidAmount = getMinimumBidAmount(item);
        return placeBid(itemId, bidderId, autoBidAmount);
    }
    
    private BigDecimal getMinimumBidAmount(Item item) {
        BigDecimal increment = item.getIncrementPrice();
        if (increment == null || increment.compareTo(BigDecimal.ZERO) <= 0) {
            increment = new BigDecimal("100");
        }
        return item.getCurrentPrice().add(increment);
    }
    
    private void notifyBidUpdate(Long itemId, Bid bid) {
        Map<String, Object> message = new HashMap<>();
        message.put("itemId", itemId);
        message.put("bidderId", bid.getBidderId());
        message.put("bidAmount", bid.getBidAmount());
        message.put("bidTime", bid.getBidTime());
        message.put("bidOrder", bid.getBidOrder());
        
        messagingTemplate.convertAndSend("/topic/auction/" + itemId, message);
        messagingTemplate.convertAndSend("/topic/auction/all", message);
    }
    
    public void markBidAsWon(Long bidId) {
        bidRepository.findById(bidId).ifPresent(bid -> {
            bid.setStatus(BidStatus.WON);
            bidRepository.save(bid);
        });
    }
}
