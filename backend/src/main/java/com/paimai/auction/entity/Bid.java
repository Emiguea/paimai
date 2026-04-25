package com.paimai.auction.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bids")
public class Bid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;
    
    @Column(name = "item_id", insertable = false, updatable = false)
    private Long itemId;
    
    @Column(nullable = false)
    private Long bidderId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal bidAmount;
    
    private LocalDateTime bidTime;
    
    @Enumerated(EnumType.STRING)
    private BidStatus status;
    
    private Integer bidOrder;
    
    public enum BidStatus {
        ACTIVE, OUTBID, WON, CANCELLED
    }
    
    @PrePersist
    protected void onCreate() {
        bidTime = LocalDateTime.now();
        if (status == null) {
            status = BidStatus.ACTIVE;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getBidderId() {
        return bidderId;
    }

    public void setBidderId(Long bidderId) {
        this.bidderId = bidderId;
    }

    public BigDecimal getBidAmount() {
        return bidAmount;
    }

    public void setBidAmount(BigDecimal bidAmount) {
        this.bidAmount = bidAmount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public void setBidTime(LocalDateTime bidTime) {
        this.bidTime = bidTime;
    }

    public BidStatus getStatus() {
        return status;
    }

    public void setStatus(BidStatus status) {
        this.status = status;
    }

    public Integer getBidOrder() {
        return bidOrder;
    }

    public void setBidOrder(Integer bidOrder) {
        this.bidOrder = bidOrder;
    }
}
