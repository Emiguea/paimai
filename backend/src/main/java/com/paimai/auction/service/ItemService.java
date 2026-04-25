package com.paimai.auction.service;

import com.paimai.auction.entity.Item;
import com.paimai.auction.entity.Item.AuctionStatus;
import com.paimai.auction.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ItemService {
    
    @Autowired
    private ItemRepository itemRepository;
    
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }
    
    public Optional<Item> getItemById(Long id) {
        return itemRepository.findById(id);
    }
    
    public List<Item> getItemsByStatus(AuctionStatus status) {
        return itemRepository.findByStatus(status);
    }
    
    public List<Item> getOngoingItems() {
        LocalDateTime now = LocalDateTime.now();
        return itemRepository.findOngoingAuctions(AuctionStatus.ONGOING, now);
    }
    
    public List<Item> getUpcomingItems() {
        return itemRepository.findByStatus(AuctionStatus.PUBLISHED);
    }
    
    public List<Item> getEndedItems() {
        return itemRepository.findByStatusIn(Arrays.asList(AuctionStatus.ENDED, AuctionStatus.SOLD));
    }
    
    public Item createItem(Item item) {
        item.setStatus(AuctionStatus.DRAFT);
        item.setCurrentPrice(item.getStartPrice());
        return itemRepository.save(item);
    }
    
    public Item updateItem(Long id, Item itemDetails) {
        return itemRepository.findById(id)
                .map(item -> {
                    item.setName(itemDetails.getName());
                    item.setDescription(itemDetails.getDescription());
                    item.setStartPrice(itemDetails.getStartPrice());
                    item.setIncrementPrice(itemDetails.getIncrementPrice());
                    item.setStartTime(itemDetails.getStartTime());
                    item.setEndTime(itemDetails.getEndTime());
                    item.setImageUrl(itemDetails.getImageUrl());
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
    }
    
    public Item publishItem(Long id) {
        return itemRepository.findById(id)
                .map(item -> {
                    if (item.getStatus() != AuctionStatus.DRAFT) {
                        throw new RuntimeException("Only draft items can be published");
                    }
                    if (item.getStartTime() == null) {
                        item.setStartTime(LocalDateTime.now());
                    }
                    item.setStatus(AuctionStatus.PUBLISHED);
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
    }
    
    public Item startAuction(Long id) {
        return itemRepository.findById(id)
                .map(item -> {
                    if (item.getStatus() != AuctionStatus.PUBLISHED) {
                        throw new RuntimeException("Only published items can be started");
                    }
                    item.setStatus(AuctionStatus.ONGOING);
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
    }
    
    public Item endAuction(Long id) {
        return itemRepository.findById(id)
                .map(item -> {
                    if (item.getStatus() != AuctionStatus.ONGOING) {
                        throw new RuntimeException("Only ongoing items can be ended");
                    }
                    item.setStatus(AuctionStatus.ENDED);
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
    }
    
    public Item cancelItem(Long id) {
        return itemRepository.findById(id)
                .map(item -> {
                    if (item.getStatus() == AuctionStatus.ONGOING) {
                        throw new RuntimeException("Cannot cancel ongoing auction");
                    }
                    item.setStatus(AuctionStatus.CANCELLED);
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found with id: " + id));
    }
    
    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }
    
    public List<Item> getItemsToStart() {
        LocalDateTime now = LocalDateTime.now();
        return itemRepository.findAuctionsToStart(AuctionStatus.PUBLISHED, now);
    }
    
    public List<Item> getItemsToEnd() {
        LocalDateTime now = LocalDateTime.now();
        return itemRepository.findEndedAuctions(AuctionStatus.ONGOING, now);
    }
}
