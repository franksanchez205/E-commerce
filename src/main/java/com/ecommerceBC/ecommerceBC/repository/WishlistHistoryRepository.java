package com.ecommerceBC.ecommerceBC.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerceBC.ecommerceBC.entity.WishlistHistory;


public interface WishlistHistoryRepository extends JpaRepository<WishlistHistory, Long> {
}
