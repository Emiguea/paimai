package com.paimai.auction.repository;

import com.paimai.auction.entity.Bid;
import com.paimai.auction.entity.Bid.BidStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {
    
    List<Bid> findByItemIdOrderByBidTimeDesc(Long itemId);
    
    List<Bid> findByBidderIdOrderByBidTimeDesc(Long bidderId);
    
    List<Bid> findByItemIdAndStatusOrderByBidAmountDesc(Long itemId, BidStatus status);
    
    @Query("SELECT b FROM Bid b WHERE b.itemId = :itemId ORDER BY b.bidAmount DESC")
    List<Bid> findHighestBidsForItem(@Param("itemId") Long itemId);
    
    @Query("SELECT MAX(b.bidAmount) FROM Bid b WHERE b.itemId = :itemId AND b.status = :status")
    Optional<java.math.BigDecimal> findHighestBidAmountForItem(@Param("itemId") Long itemId, @Param("status") BidStatus status);
    
    @Query("SELECT COUNT(b) FROM Bid b WHERE b.itemId = :itemId")
    int countByItemId(@Param("itemId") Long itemId);
    
    @Query("SELECT b FROM Bid b WHERE b.itemId = :itemId AND b.status = :status ORDER BY b.bidAmount DESC, b.bidTime ASC")
    List<Bid> findWinningBidsForItem(@Param("itemId") Long itemId, @Param("status") BidStatus status);
}
