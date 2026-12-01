package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.Category_Create;
import com.MyPath.S_B.DTOS.returns.Category_WithoutProducts;
import com.MyPath.S_B.DataBase.Category_Repo;
import com.MyPath.S_B.Entity.Products.Category;
import com.MyPath.S_B.Exceptions.throwException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class Category_Service {
    @Autowired
    private Category_Repo category_Repo;

    public List<Category_WithoutProducts> findAll() {
        return category_Repo.findAll().stream()
                .map(this::toCategory_R).toList();
    }

    public Category_WithoutProducts findOne(UUID Id) {
        return category_Repo.findById(Id)
                .map(this::toCategory_R).orElseThrow(() -> throwException.Global("Category with id " + Id + " not found", 404));
    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public Category_WithoutProducts add(Category_Create c) {
        category_Repo.findOneByName(c.name()).ifPresent(category -> {
            throw throwException.Global("Category with name " + c.name() + " already exists", 400);
        });
        Category C = new Category();
        C.setName(c.name());
        C.setDescription(c.description());
        category_Repo.save(C);
        return toCategory_R(C);
    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public Category_WithoutProducts delete(UUID Id) {
        Category C = category_Repo.findById(Id).orElseThrow(() -> throwException.Global("Category with id " + Id + " not found", 404));
        category_Repo.delete(C);
        return toCategory_R(C);
    }


    private Category_WithoutProducts toCategory_R(Category category) {
        return new Category_WithoutProducts(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }


//    private List<ProductDto> toProductDto(List<Product> products) {
//        return products.stream()
//                .map(product -> new ProductDto(
//                        product.getId(),
//                        product.getName(),
//                        product.getDescription(),
//                        product.getPrice(),
//                        product.getStock(),
//                        LocalDateTime.now(),
//                        product.getCategory().getName(),
//                        product.getImg()
//                ))
//                .toList();
//    }
//

    //product_repo.findAll().stream().filter(p -> p.getCategory().getId()==category2.getId()).toList();
}
