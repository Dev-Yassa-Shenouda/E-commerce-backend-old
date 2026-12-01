package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.ProductDetailsDto;
import com.MyPath.S_B.DTOS.returns.ProductDto;
import com.MyPath.S_B.DataBase.*;
import com.MyPath.S_B.Entity.Faq;
import com.MyPath.S_B.Entity.Products.Category;
import com.MyPath.S_B.Entity.Products.Product;
import com.MyPath.S_B.Entity.Products.Review;
import com.MyPath.S_B.Exceptions.throwException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class Product_Service {
    @Autowired
    private Product_Repo product_Repo;
    @Autowired
    private Category_Repo category_Repo;
    @Autowired
    private Account_Repo account_Repo;
    @Autowired
    private Review_Repo review_repo;
    @Autowired
    private Faq_Repo faq_repo;

    public List<ProductDto> getProducts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return product_Repo.findAll(pageable).stream().map(Product::getDto).toList();
    }

    public List<ProductDto> findAll() {
        return product_Repo.findAll().stream().map(Product::getDto).toList();
    }

    public List<ProductDto> getProductByName(String name) {
        return product_Repo.findAllByNameContainingIgnoreCase(name).stream().map(Product::getDto).toList();
    }

    public ProductDto findOneByName(String name) {
        return product_Repo.findOneByNameIgnoreCase(name).map(Product::getDto).orElseThrow(() -> throwException.Global("Product with name " + name + " not found", 404));
    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public ProductDto add(ProductDto product_Create) {
        Product p = product_Repo.findOneByNameIgnoreCase(product_Create.getName()).orElse(null);
        if (p != null) {
            throw throwException.Global("Product with name " + product_Create.getName() + " already exists", 400);
        }

        Product product = new Product();
        product.setCategory(category_Repo.findOneByName(product_Create.getCategory()).orElseThrow(() -> throwException.Global("Category with name " + product_Create.getCategory() + " not found", 404)));
        product.setName(product_Create.getName());
        product.setDescription(product_Create.getDescription());
        product.setPrice(product_Create.getPrice());
        product.setStock(product_Create.getStock());
        product.setImg(product_Create.getImg());
        return product_Repo.save(product).getDto();
    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public boolean delete(UUID Id) {
        Optional<Product> p = product_Repo.findById(Id);
        if (p.isPresent()) {
            product_Repo.deleteById(p.get().getId());
            return true;
        }
        return false;
    }

    public ProductDto getProductById(UUID productId) {
        Optional<Product> optionalProduct = product_Repo.findById(productId);
        return optionalProduct.isPresent() ? optionalProduct.get().getDto() : null;
    }

    public ProductDto updateProduct(UUID productId, ProductDto productDto) {
        Optional<Product> optionalProduct = product_Repo.findById(productId);
        Optional<Category> optionalCategory = category_Repo.findOneByName(productDto.getCategory());
        if (optionalProduct.isPresent() && optionalCategory.isPresent()) {
            Product product = optionalProduct.get();

            product.setName(productDto.getName());
            product.setPrice(productDto.getPrice());
            product.setDescription(productDto.getDescription());
            product.setCategory(optionalCategory.get());
            product.setStock(productDto.getStock());

            if (productDto.getImg() != null) {
                product.setImg(productDto.getImg());
            }
            return product_Repo.save(product).getDto();
        }
        return null;
    }

    public ProductDetailsDto getProductDetailById(UUID productId) {
        Optional<Product> optionalProduct = product_Repo.findById(productId);
        if (optionalProduct.isPresent()) {
            List<Faq> faqList = faq_repo.findAllByProductId(productId);
            List<Review> reviewList = review_repo.findAllByProductId(productId);

            ProductDetailsDto productDetailsDto = new ProductDetailsDto();
            productDetailsDto.setProductDto(optionalProduct.get().getDto());
            productDetailsDto.setFaqDtoList(faqList.stream().map(Faq::getFaqDto).toList());
            productDetailsDto.setReviewDtoList(reviewList.stream().map(Review::toDto).toList());

            return productDetailsDto;
        }
        return null;
    }


//    @Transactional
//    public String AddReview(Review_Create review_create) {
//        Account account = account_Repo.findById(review_create.accountId()).orElseThrow(() -> new RuntimeException("Account not found"));
//        List<Order> Orders = account.getOrders();
//        boolean t = true;
//        for (Order Order : Orders) {
//            for (OrderItem orderItem : Order.getOrderItems()) {
//                if (Order.getStatus().equals(OrderStatus.DELIVERED) && orderItem.getProduct().getId().equals(review_create.productId())) {
//                    Review r = new Review();
//                    r.setAccount(account);
//                    r.setProduct(orderItem.getProduct());
//                    r.setContent(review_create.review());
//                    r.setStars(review_create.star());
//                    review_repo.save(r);
//                    t = false;
//                }
//            }
//        }
//        if (t) {
//            throw throwException.Global("you can't review this product because you haven't bought it or it hasn't been delivered yet", 400);
//        }
//        return "Thank you for your review!";
//    }

}
