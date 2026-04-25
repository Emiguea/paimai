package com.paimai.auction.controller;

import com.paimai.auction.entity.Bid;
import com.paimai.auction.service.BidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bids")
@CrossOrigin(origins = "*")
public class BidController {
    
    @Autowired
    private BidService bidService;
    
    @GetMapping("/item/{itemId}")
    public List<Bid> getBidsByItemId(@PathVariable Long itemId) {
        return bidService.getBidsByItemId(itemId);
    }
    
    @GetMapping("/bidder/{bidderId}")
    public List<Bid> getBidsByBidderId(@PathVariable Long bidderId) {
        return bidService.getBidsByBidderId(bidderId);
    }
    
    @GetMapping("/item/{itemId}/highest")
    public ResponseEntity<Bid> getHighestBidForItem(@PathVariable Long itemId) {
        return bidService.getHighestBidForItem(itemId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> placeBid(@RequestBody Map<String, Object> bidRequest) {
        try {
            Long itemId = ((Number) bidRequest.get("itemId")).longValue();
            Long bidderId = ((Number) bidRequest.get("bidderId")).longValue();
            BigDecimal bidAmount = new BigDecimal(bidRequest.get("bidAmount").toString());
            
            Bid bid = bidService.placeBid(itemId, bidderId, bidAmount);
            return ResponseEntity.ok(bid);
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body("Invalid number format");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/auto")
    public ResponseEntity<?> placeAutoBid(@RequestBody Map<String, Object> bidRequest) {
        try {
            Long itemId = ((Number) bidRequest.get("itemId")).longValue();
            Long bidderId = ((Number) bidRequest.get("bidderId")).longValue();
            
            Bid bid = bidService.placeAutoBid(itemId, bidderId);
            return ResponseEntity.ok(bid);
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body("Invalid number format");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
