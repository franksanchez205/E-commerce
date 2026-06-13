package com.ecommerceBC.ecommerceBC.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecommerceBC.ecommerceBC.entity.Products;

public interface ProductRepository extends JpaRepository<Products, Long> {


    @Query("SELECT p FROM Products p WHERE p.name = :name")
    Optional<Products> findByName(String name);
}
