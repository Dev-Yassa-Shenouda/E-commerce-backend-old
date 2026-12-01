package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Products.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface Product_Repo extends JpaRepository<Product, UUID> {
    Optional<Product> findOneByNameIgnoreCase(String name);
    List<Product> findAllByNameContainingIgnoreCase(String productName);

    List<Product> findTop5ByStockLessThanEqualOrderByStockAsc(int stock);

    long countByStockLessThanEqual(int stock);

    @Query("SELECT COALESCE(SUM(p.stock), 0) FROM Product p")
    Long calculateTotalStock();

}
