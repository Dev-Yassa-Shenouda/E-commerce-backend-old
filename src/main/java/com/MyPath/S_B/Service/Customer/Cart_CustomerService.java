package com.MyPath.S_B.Service.Customer;

import com.MyPath.S_B.DTOS.ProductInCartDto;
import com.MyPath.S_B.DTOS.returns.CartItemsDto;
import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.DTOS.returns.PlaceOrderDto;
import com.MyPath.S_B.DataBase.*;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Cart.CartItems;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Order.Coupon;
import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Entity.Products.Product;
import com.MyPath.S_B.Exceptions.ValidationException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class Cart_CustomerService {
    @Autowired
    private Account_Repo account_repo;
    @Autowired
    private Product_Repo product_repo;
    @Autowired
    private CartItems_Repo cartItems_repo;
    @Autowired
    private Order_Repo order_repo;
    @Autowired
    private Coupon_Repo coupon_repo;

    @PreAuthorize("@securityAuth.isOwner(#id)")
    public OrderDto getCartByAccountId(UUID id) {
        Order order = order_repo.findByAccount_IdAndOrderStatus(id, OrderStatus.PENDING);
        List<CartItemsDto> cartItemsDtos = order.getCartItems().stream().map(CartItems::getCartDto).toList();
        OrderDto orderDto = new OrderDto();
        orderDto.setAmount(order.getAmount());
        orderDto.setId(order.getId());
        orderDto.setDiscount(order.getDiscount());
        orderDto.setOrderStatus(order.getOrderStatus());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setCartItems(cartItemsDtos);

        if (order.getCoupon() != null) {
            orderDto.setCouponName(order.getCoupon().getName());
        }
        return orderDto;
    }

    @Transactional
    @PreAuthorize("@securityAuth.isOwner(#addProductInCartDto.accountId())")
    public ResponseEntity<?> addProductToCart(ProductInCartDto addProductInCartDto) {
        Order activeOrder = order_repo.findByAccount_IdAndOrderStatus(addProductInCartDto.accountId(), OrderStatus.PENDING);
        System.out.println(activeOrder != null ? activeOrder.getId() : "No active order");
        Optional<CartItems> optionalCartItems = cartItems_repo.findByProductIdAndOrderIdAndAccountId(addProductInCartDto.productId(), activeOrder.getId(), addProductInCartDto.accountId());
        if (optionalCartItems.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null);
        } else {
            Optional<Product> optionalProduct = product_repo.findById(addProductInCartDto.productId());
            Optional<Account> optionalAccount = account_repo.findById(addProductInCartDto.accountId());
            if (optionalProduct.isPresent() && optionalAccount.isPresent()) {
                CartItems cartItems = new CartItems();
                cartItems.setProduct(optionalProduct.get());
                cartItems.setAccount(optionalAccount.get());
                cartItems.setQuantity(1);
                cartItems.setPrice(optionalProduct.get().getPrice());
                cartItems.setOrder(activeOrder);

                CartItems newCartItems = cartItems_repo.save(cartItems);

                activeOrder.setTotalAmount(activeOrder.getTotalAmount() + newCartItems.getPrice());
                activeOrder.setAmount(activeOrder.getAmount() + newCartItems.getPrice());
                activeOrder.getCartItems().add(cartItems);

                order_repo.save(activeOrder);
                return ResponseEntity.status(HttpStatus.CREATED).body(cartItems.getId());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product or Account not found");
            }
        }
    }

    public OrderDto applyCoupon(UUID accountId, String code) {
        Order activeOrder = order_repo.findByAccount_IdAndOrderStatus(accountId, OrderStatus.PENDING);
        Coupon coupon = coupon_repo.findByCode(code).orElseThrow(() -> new ValidationException("Code not found"));
        if (couponIsExpired(coupon)) {
            throw new ValidationException("Coupon is expired");
        }
        double discountAmount = ((coupon.getDiscountValue()) / 100.0) * activeOrder.getTotalAmount();
        double netAmount = activeOrder.getTotalAmount() - discountAmount;
        activeOrder.setAmount((long) netAmount);
        activeOrder.setDiscount((long) discountAmount);
        activeOrder.setCoupon(coupon);
        order_repo.save(activeOrder);
        return activeOrder.toDto();
    }

    private boolean couponIsExpired(Coupon coupon) {
        LocalDateTime currentDate = LocalDateTime.now();
        LocalDateTime expirationDate = coupon.getExpiryDate();
        return expirationDate != null && expirationDate.isBefore(currentDate);
    }


    public OrderDto increaseProductQuantity(ProductInCartDto addProductInCartDto) {
        Order activeOrder = order_repo.findByAccount_IdAndOrderStatus(addProductInCartDto.accountId(), OrderStatus.PENDING);
        Optional<Product> optionalProduct = product_repo.findById(addProductInCartDto.productId());
        Optional<CartItems> optionalCartItems = cartItems_repo.findByProductIdAndOrderIdAndAccountId(
                addProductInCartDto.productId(), activeOrder.getId(), addProductInCartDto.accountId()
        );

        if (optionalProduct.isPresent() && optionalCartItems.isPresent()) {
            CartItems cartItems = optionalCartItems.get();
            Product product = optionalProduct.get();
            activeOrder.setAmount(activeOrder.getAmount() + product.getPrice());
            activeOrder.setTotalAmount(activeOrder.getTotalAmount() + product.getPrice());

            cartItems.setQuantity(cartItems.getQuantity() + 1);

            if (activeOrder.getCoupon() != null) {
                double discountAmount = ((activeOrder.getCoupon().getDiscountValue()) / 100.0) * activeOrder.getTotalAmount();
                double netAmount = activeOrder.getTotalAmount() - discountAmount;
                activeOrder.setAmount((long) netAmount);
                activeOrder.setDiscount((long) discountAmount);
            }

            cartItems_repo.save(cartItems);
            order_repo.save(activeOrder);
            return activeOrder.toDto();

        }
        return null;

    }

    public OrderDto decreaseProductQuantity(ProductInCartDto addProductInCartDto) {
        Order activeOrder = order_repo.findByAccount_IdAndOrderStatus(addProductInCartDto.accountId(), OrderStatus.PENDING);
        Optional<Product> optionalProduct = product_repo.findById(addProductInCartDto.productId());
        Optional<CartItems> optionalCartItems = cartItems_repo.findByProductIdAndOrderIdAndAccountId(
                addProductInCartDto.productId(), activeOrder.getId(), addProductInCartDto.accountId()
        );

        if (optionalProduct.isPresent() && optionalCartItems.isPresent()) {
            CartItems cartItems = optionalCartItems.get();
            Product product = optionalProduct.get();
            activeOrder.setAmount(activeOrder.getAmount() + product.getPrice());
            activeOrder.setTotalAmount(activeOrder.getTotalAmount() + product.getPrice());

            cartItems.setQuantity(cartItems.getQuantity() - 1);

            if (activeOrder.getCoupon() != null) {
                double discountAmount = ((activeOrder.getCoupon().getDiscountValue()) / 100.0) * activeOrder.getTotalAmount();
                double netAmount = activeOrder.getTotalAmount() - discountAmount;
                activeOrder.setAmount((long) netAmount);
                activeOrder.setDiscount((long) discountAmount);
            }

            cartItems_repo.save(cartItems);
            order_repo.save(activeOrder);
            return activeOrder.toDto();

        }
        return null;
    }

    public OrderDto placeOrder(PlaceOrderDto placeOrderDto) {
        Order activeOrder = order_repo.findByAccount_IdAndOrderStatus(placeOrderDto.getAccountId(), OrderStatus.PENDING);
        Optional<Account> optionalAccount = account_repo.findById(placeOrderDto.getAccountId());
        if (optionalAccount.isPresent()) {
            activeOrder.setDescription(placeOrderDto.getDescription());
            activeOrder.setAddress(placeOrderDto.getAddress());
            activeOrder.setDate(LocalDateTime.now());
            activeOrder.setOrderStatus(OrderStatus.PLACED);
            activeOrder.setTrackingId(UUID.randomUUID());
            order_repo.save(activeOrder);

            Order order = new Order();
            order.setAccount(optionalAccount.get());
            order.setOrderStatus(OrderStatus.PENDING);
            order.setAmount(0L);
            order.setTotalAmount(0L);
            order.setDiscount(0L);
            order_repo.save(order);
            return activeOrder.toDto();
        }
        return null;
    }

    public List<OrderDto> getMyPlacedOrders(UUID accountId) {
        return order_repo.findByAccountIdAndOrderStatusIn(
                        accountId,
                        Arrays.asList(OrderStatus.PLACED, OrderStatus.SHIPPED, OrderStatus.DELIVERED))
                .stream().map(Order::toDto).toList();
    }

    public OrderDto searchOrderByTrackingId(UUID trackingId) {
        return order_repo.findByTrackingId(trackingId).map(Order::toDto).orElse(null);
    }


//        Account account = account_repo.findById(productINCart.getAccountUUID()).orElseThrow(() -> throwException.Global("Account with id " + productINCart.getAccountUUID() + " not found", 404));
//        Product product = product_repo.findById(productINCart.getProductUUID()).orElseThrow(() -> throwException.Global("Product with id " + productINCart.getProductUUID() + " not found", 404));
//        Cart cart = account.getCart();
//        CartItems CartItems = cart.getCartItems().stream().filter(c -> c.getProduct().getId().equals(product.getId())).findFirst().orElse(null);
//        if (CartItems == null) {
//            if (product.getStock() >= productINCart.getQuantity() && productINCart.getQuantity() > 0) {
//                CartItems newCartItems = new CartItems();
//                newCartItems.setProduct(product);
//                newCartItems.setCart(cart);
//                newCartItems.setQuantity(productINCart.getQuantity());
//                CartItemss_Repo.save(newCartItems);
//                cart.getCartItems().add(newCartItems);
//            }else {
//                throw throwException.Global("must provide quantity to add or remove", 400);
//            }
//        } else {
//            if (productINCart.getQuantity() < 0) {
//                if (Math.abs(productINCart.getQuantity()) >= CartItems.getQuantity()) {
//                    deleteProductFromCart(productINCart);
//                } else {
//                    CartItems.setQuantity(CartItems.getQuantity() + productINCart.getQuantity());
//                }
//            } else if (productINCart.getQuantity() > 0) {
//                if (product.getStock() < CartItems.getQuantity() + productINCart.getQuantity()) {
//                    throw throwException.Global("Product with id " + product.getName() + " is out of stock ,only " + product.getStock() + " left", 400);
//                }
//                CartItems.setQuantity(CartItems.getQuantity() + productINCart.getQuantity());
//            } else {
//                throw throwException.Global("must provide quantity to add or remove", 400);
//            }
//            CartItemss_Repo.save(CartItems);
//        }
//
//        cart_Repo.save(cart);
//        return toCart_R(cart);
//
//    @Transactional
//    @PreAuthorize("@securityAuth.isOwner(#productINCart.getAccountUUID())")
//    public Cart_R deleteProductFromCart(ProductINCart productINCart) {
//        Account account = account_repo.findById(productINCart.getAccountUUID()).orElseThrow(() -> throwException.Global("Customer with id " + productINCart.getAccountUUID() + " not found", 404));
//        Product product = product_repo.findById(productINCart.getProductUUID()).orElseThrow(() -> throwException.Global("Product with id " + productINCart.getProductUUID() + " not found", 404));
//        Cart cart = account.getCart();
//
//        CartItems CartItems = cart.getCartItems().stream().filter(c -> c.getProduct().getId().equals(product.getId())).findFirst().orElse(null);
//        if (CartItems == null) {
//            throw throwException.Global("Product with id " + productINCart.getProductUUID() + " not found in cart", 404);
//        }
//        cart.getCartItems().remove(CartItems);
//        cart_Repo.save(cart);
//        return toCart_R(cart);
//    }
//
//    @Transactional
//    @PreAuthorize("@securityAuth.isOwner(#productINCart.getAccountUUID())")
//    public Cart_R NoSelectProduct(ProductINCart productINCart) {
//        Account account = account_repo.findById(productINCart.getAccountUUID()).orElseThrow(() -> throwException.Global("Customer with id " + productINCart.getAccountUUID() + " not found", 404));
//        Product product = product_repo.findById(productINCart.getProductUUID()).orElseThrow(() -> throwException.Global("Product with id " + productINCart.getProductUUID() + " not found", 404));
//        Cart cart = account.getCart();
//
//        CartItems CartItems = cart.getCartItems().stream().filter(c -> c.getProduct().getId().equals(product.getId())).findFirst().orElse(null);
//        if (CartItems == null) {
//            throw throwException.Global("Product with id " + productINCart.getProductUUID() + " not found in cart", 404);
//        }
//        CartItems.setSelected(false);
//        CartItemss_Repo.save(CartItems);
//        return toCart_R(cart);
//    }
//
//    @Transactional
//    public Cart_R toCart_R(Cart cart) {
//        return new Cart_R(cart.getId(),
//                cart.getAccount().getId(),
//                cart.getAccount().getUsername(),
//                cart.getCartItems().stream()
//                        .map(item -> new CartItems_R(
//                                item.getId(),
//                                item.getProduct().getId(),
//                                item.getProduct().getName(),
//                                item.getQuantity(),
//                                item.isSelected()
//                        ))
//                        .toList()
//        );
//    }

}
