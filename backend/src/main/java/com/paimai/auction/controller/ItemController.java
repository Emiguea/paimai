package com.paimai.auction.controller;

import com.paimai.auction.entity.Item;
import com.paimai.auction.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*")
public class ItemController {
    
    @Autowired
    private ItemService itemService;
    
    @GetMapping
    public List<Item> getAllItems() {
        return itemService.getAllItems();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable Long id) {
        return itemService.getItemById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/ongoing")
    public List<Item> getOngoingItems() {
        return itemService.getOngoingItems();
    }
    
    @GetMapping("/status/upcoming")
    public List<Item> getUpcomingItems() {
        return itemService.getUpcomingItems();
    }
    
    @GetMapping("/status/ended")
    public List<Item> getEndedItems() {
        return itemService.getEndedItems();
    }
    
    @PostMapping
    public Item createItem(@RequestBody Item item) {
        return itemService.createItem(item);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(@PathVariable Long id, @RequestBody Item itemDetails) {
        try {
            Item updatedItem = itemService.updateItem(id, itemDetails);
            return ResponseEntity.ok(updatedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PutMapping("/{id}/publish")
    public ResponseEntity<Item> publishItem(@PathVariable Long id) {
        try {
            Item publishedItem = itemService.publishItem(id);
            return ResponseEntity.ok(publishedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/start")
    public ResponseEntity<Item> startAuction(@PathVariable Long id) {
        try {
            Item startedItem = itemService.startAuction(id);
            return ResponseEntity.ok(startedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/end")
    public ResponseEntity<Item> endAuction(@PathVariable Long id) {
        try {
            Item endedItem = itemService.endAuction(id);
            return ResponseEntity.ok(endedItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Item> cancelItem(@PathVariable Long id) {
        try {
            Item cancelledItem = itemService.cancelItem(id);
            return ResponseEntity.ok(cancelledItem);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
