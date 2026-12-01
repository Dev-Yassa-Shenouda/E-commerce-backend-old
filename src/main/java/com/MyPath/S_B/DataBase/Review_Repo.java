package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Products.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface Review_Repo extends JpaRepository<Review, UUID> {


    List<Review> findAllByProductId(UUID productId);
}
