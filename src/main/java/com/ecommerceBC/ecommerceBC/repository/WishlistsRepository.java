package com.ecommerceBC.ecommerceBC.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerceBC.ecommerceBC.entity.Wishlists;


public interface WishlistsRepository extends JpaRepository<Wishlists, Long> {

@Query("SELECT COUNT(w) > 0 FROM Wishlists w WHERE w.id = :id AND w.product.id = :productId")
boolean existsByIdAndProductId(@Param("id") Long id, @Param("productId") Long productId);

   
    @Query("SELECT w FROM Wishlists w WHERE w.user.id = :userId")
    java.util.List<Wishlists> findByUserId(@Param("userId") Long userId);
}
