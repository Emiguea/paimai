package com.paimai.auction.repository;

import com.paimai.auction.entity.Item;
import com.paimai.auction.entity.Item.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    
    List<Item> findByStatus(AuctionStatus status);
    
    List<Item> findBySellerId(Long sellerId);
    
    List<Item> findByStatusIn(List<AuctionStatus> statuses);
    
    @Query("SELECT i FROM Item i WHERE i.status = :status AND i.endTime <= :currentTime")
    List<Item> findEndedAuctions(@Param("status") AuctionStatus status, @Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT i FROM Item i WHERE i.status = :status AND i.startTime <= :currentTime AND i.endTime > :currentTime")
    List<Item> findOngoingAuctions(@Param("status") AuctionStatus status, @Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT i FROM Item i WHERE i.status = :publishedStatus AND i.startTime <= :currentTime")
    List<Item> findAuctionsToStart(@Param("publishedStatus") AuctionStatus publishedStatus, @Param("currentTime") LocalDateTime currentTime);
    
    Optional<Item> findByIdAndStatus(Long id, AuctionStatus status);
}
