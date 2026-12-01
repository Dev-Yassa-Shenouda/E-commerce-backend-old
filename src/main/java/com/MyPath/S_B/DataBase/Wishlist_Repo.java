package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Products.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface Wishlist_Repo extends JpaRepository<Wishlist, UUID> {
    Optional<Wishlist> findAllByAccountId(UUID accountId);
}
