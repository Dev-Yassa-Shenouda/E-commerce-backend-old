package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Products.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface DashboardProductRepository extends JpaRepository<Product, UUID> {


}