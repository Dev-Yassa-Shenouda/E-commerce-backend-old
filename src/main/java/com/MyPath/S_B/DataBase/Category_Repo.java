package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Products.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface Category_Repo extends JpaRepository<Category, UUID> {

    Optional<Category> findOneByName(String category);
}
