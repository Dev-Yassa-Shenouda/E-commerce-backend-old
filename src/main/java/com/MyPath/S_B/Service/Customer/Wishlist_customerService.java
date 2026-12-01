package com.MyPath.S_B.Service.Customer;

import com.MyPath.S_B.DTOS.WishlistDto;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.Product_Repo;
import com.MyPath.S_B.DataBase.Wishlist_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Products.Product;
import com.MyPath.S_B.Entity.Products.Wishlist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class Wishlist_customerService {

    private final Product_Repo product_repo;
    private final Account_Repo account_repo;
    private final Wishlist_Repo wishlist_repo;

    public WishlistDto addProductToWishlist(WishlistDto wishlistDto) {
        Optional<Product> optionalProduct = product_repo.findById(wishlistDto.getProductId());
        Optional<Account> optionalAccount = account_repo.findById(wishlistDto.getAccountId());

        if (optionalProduct.isPresent() && optionalAccount.isPresent()) {
            Wishlist wishlist = new Wishlist();
            wishlist.setProduct(optionalProduct.get());
            wishlist.setAccount(optionalAccount.get());
            return wishlist_repo.save(wishlist).toDto();
        }
        return null;
    }

    public List<WishlistDto> getWishlistByAccountId(UUID accountId){
        return wishlist_repo.findAllByAccountId(accountId).stream().map(Wishlist::toDto).toList();
    }

}