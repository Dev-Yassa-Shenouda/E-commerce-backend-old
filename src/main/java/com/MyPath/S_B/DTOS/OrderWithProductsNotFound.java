package com.MyPath.S_B.DTOS;

import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Entity.Products.Product;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OrderWithProductsNotFound {
    Order Order;
    List<Product> nonProducts = new ArrayList<>();
}
