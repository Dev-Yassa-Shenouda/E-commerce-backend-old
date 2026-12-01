package com.MyPath.S_B.Service.Customer;


import com.MyPath.S_B.DTOS.OrderedProductsResponseDto;
import com.MyPath.S_B.DTOS.ReviewDto;
import com.MyPath.S_B.DTOS.returns.ProductDto;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.Order_Repo;
import com.MyPath.S_B.DataBase.Product_Repo;
import com.MyPath.S_B.DataBase.Review_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Cart.CartItems;
import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Entity.Products.Product;
import com.MyPath.S_B.Entity.Products.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Review_CustomerService {

    private final Order_Repo order_repo;
    private final Product_Repo product_repo;
    private final Account_Repo account_repo;
    private final Review_Repo review_repo;

    public OrderedProductsResponseDto getOrderEdProductsDetailsByOrderId(UUID orderId) {
        Optional<Order> optionalOrder = order_repo.findById(orderId);
        OrderedProductsResponseDto orderedProductsResponseDto = new OrderedProductsResponseDto();
        if (optionalOrder.isPresent()) {
            orderedProductsResponseDto.setOrderAmount(optionalOrder.get().getAmount());

            List<ProductDto> productDtoList = new ArrayList<>();
            for (CartItems i : optionalOrder.get().getCartItems()) {
                ProductDto productDto = new ProductDto();
                productDto.setId(i.getProduct().getId());
                productDto.setName(i.getProduct().getName());
                productDto.setPrice(i.getPrice());
                productDto.setQuantity(i.getQuantity());
                productDto.setImg(i.getProduct().getImg());
                productDtoList.add(productDto);
            }
            orderedProductsResponseDto.setProductsDtoList(productDtoList);
        }
        return orderedProductsResponseDto;
    }


    public ReviewDto giveReview(ReviewDto reviewDto) throws IOException {
        Optional<Product> optionalProduct = product_repo.findById(reviewDto.getProductId());
        Optional<Account> optionalAccount = account_repo.findById(reviewDto.getAccountId());


        if (optionalProduct.isPresent() && optionalAccount.isPresent()) {
            Review review = new Review();
            review.setRating(reviewDto.getRating());
            review.setDescription(reviewDto.getDescription());
            review.setImg(reviewDto.getImg().getBytes());
            review.setAccount(optionalAccount.get());
            review.setProduct(optionalProduct.get());

            return review_repo.save(review).toDto();
        }
        return null;
    }


}

