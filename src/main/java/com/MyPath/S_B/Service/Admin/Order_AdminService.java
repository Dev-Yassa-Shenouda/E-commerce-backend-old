package com.MyPath.S_B.Service.Admin;

import com.MyPath.S_B.DTOS.AnalyticsResponse;
import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.DataBase.*;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Service.Payment_Service;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class Order_AdminService {
    @Autowired
    private Order_Repo order_Repo;
    @Autowired
    private Account_Repo account_Repo;
    @Autowired
    private Product_Repo product_Repo;
    @Autowired
    private Coupon_Repo coupon_Repo;
    @Autowired
    private Payment_Service payment_Service;
    @Autowired
    private Payment_Repo payment_Repo;
//
//    @PreAuthorize("@securityAuth.isOwner_Admin(#Id)")
//    public Order_R findOne(UUID Id) {
//        return order_Repo.findById(Id).map(this::toOrder_R).orElseThrow(() -> throwException.Global("Order with id " + Id + " not found", 404));
//    }

    @PreAuthorize("@securityAuth.isAdmin()")
    public List<OrderDto> getAllPlacedOrders() {
        List<Order> orderList = order_Repo.findAllByOrderStatusIn(List.of(OrderStatus.PLACED, OrderStatus.SHIPPED, OrderStatus.DELIVERED));
        return orderList.stream().map(Order::toDto).toList();
    }


    @Transactional
    @PreAuthorize("@securityAuth.isAdmin()")
    public OrderDto changeOrderStatus(UUID orderId, OrderStatus status) {
        Optional<Order> optionalOrder = order_Repo.findById(orderId);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            if (Objects.equals(status, OrderStatus.SHIPPED)) {
                order.setOrderStatus(OrderStatus.SHIPPED);
            } else if (Objects.equals(status, OrderStatus.DELIVERED)) {
                order.setOrderStatus(OrderStatus.DELIVERED);
            }
            return order_Repo.save(order).toDto();
        }
        return null;
    }

    public AnalyticsResponse calculateAnalytics() {
        LocalDate currentDate = LocalDate.now();
        LocalDate previousMonthDate = currentDate.minusMonths(1);
        Long currentMonthOrders = getTotalOrdersForMonth(currentDate.getMonthValue(), currentDate.getYear());
        Long previousMonthOrders = getTotalOrdersForMonth(previousMonthDate.getMonthValue(), previousMonthDate.getYear());
        Long currentMonthEarnings = getTotalEarningsForMonth(currentDate.getMonthValue(), currentDate.getYear());
        Long previousMonthEarnings = getTotalEarningsForMonth(previousMonthDate.getMonthValue(), previousMonthDate.getYear());
        Long placed = order_Repo.countByOrderStatus(OrderStatus.PLACED);
        Long shipped = order_Repo.countByOrderStatus(OrderStatus.SHIPPED);
        Long delivered = order_Repo.countByOrderStatus(OrderStatus.DELIVERED);
        return new AnalyticsResponse(placed, shipped, delivered, currentMonthOrders, previousMonthOrders, currentMonthEarnings, previousMonthEarnings);
    }

    private Long getTotalOrdersForMonth(int month, int year) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.plusMonths(1).atDay(1).atStartOfDay();
        return order_Repo.countByDateGreaterThanEqualAndDateLessThanAndOrderStatus(startDate, endDate, OrderStatus.DELIVERED);
    }

    private Long getTotalEarningsForMonth(int month, int year) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.plusMonths(1).atDay(1).atStartOfDay();
        List<Order> orders = order_Repo.findByDateGreaterThanEqualAndDateLessThanAndOrderStatus(startDate, endDate, OrderStatus.DELIVERED);
        return orders.stream().map(Order::getAmount).filter(Objects::nonNull).mapToLong(Number::longValue).sum();
    }


//    @PreAuthorize("@securityAuth.isOwner_Admin(#accountId)")
//    public List<Order_R> findOrderForAccount(UUID accountId) {
//        return order_Repo.findAllByAccount_Id(accountId)
//                .orElseThrow(() -> throwException.Global("No orders found for customer with id " + accountId, 404))
//                .stream()
//                .map(this::toOrder_R)
//                .toList();
//    }
//
//    @Transactional
//    @PreAuthorize("@securityAuth.isOwner(#orderCreate.accountId)")
//    public OrderWithProductsNotFound addOrder(Order_Create orderCreate) {
//        Account account = account_Repo.findById(orderCreate.accountId()).orElseThrow(() -> throwException.Global("Account with id " + orderCreate.accountId() + " not found", 404));
//        Cart cart = account.getCart();
//        Order Order = new Order();
//        List<Product> nonProducts = new ArrayList<>();
//        List<CartItems> CartItemss = new ArrayList<>();
//
//        double sum = 0;
//        if (!cart.getCartItems().isEmpty()) {
//            for (CartItems C : cart.getCartItems()) {
//                OrderItem orderItem = new OrderItem();
//                if (C.isSelected()) {
//                    Product product = C.getProduct();
//                    if (product.getStock() < C.getQuantity()) {
//                        nonProducts.add(product);
//                        continue;
//                    }
//
//                    orderItem.setProduct(product);
//                    orderItem.setQuantity(C.getQuantity());
//                    orderItem.setPriceAtOrder(product.getPrice());
//                    orderItem.setOrder(Order);
//
//                    product.setStock(product.getStock() - C.getQuantity());
//                    product_Repo.save(product);
//                    Order.getOrderItems().add(orderItem);
//                    CartItemss.add(C);
//                    sum += product.getPrice() * C.getQuantity();
//                }
//            }
//        } else {
//            throw throwException.Global("Your cart is empty, please add products to your cart before creating an order", 400);
//        }
//        cart.getCartItems().removeAll(CartItemss);
//        cart_Repo.save(cart);
//        PAYMENT payment = new PAYMENT();
//        double flatAfterDiscount = 0.0;
//        if (orderCreate.coupon() != null) {
//            Coupon coupon = coupon_Repo.findOneByCode(orderCreate.coupon()).orElseThrow(() -> throwException.Global("Coupon with code " + orderCreate.coupon() + " not found", 404));
//            if (coupon.getExpiryDate().isBefore(LocalDateTime.now())) {
//                throw throwException.Global("Coupon with code " + coupon + " is expired", 400);
//            }
//            if (coupon.getUsageLimit() == 0) {
//                throw throwException.Global("Coupon with code " + coupon.getCode() + " has reached its usage limit", 400);
//            }
//
//            if (sum >= coupon.getMinOrderValue()) {
//                if (Objects.equals(coupon.getDiscountType(), DiscountType.PERCENTAGE)) {
//                    Order.setDiscount((coupon.getDiscountValue() + "%"));
//                    flatAfterDiscount = (sum - (sum * coupon.getDiscountValue() / 100));
//                    System.out.println("flatAfterDiscount = " + flatAfterDiscount);
//                } else {
//                    Order.setDiscount(coupon.getDiscountValue() + "$");
//                    flatAfterDiscount = (sum - coupon.getDiscountValue());
//                    System.out.println("flatAfterDiscount = " + flatAfterDiscount);
//                }
//                coupon.getOrders().add(Order);
//                coupon.setUsageLimit(coupon.getUsageLimit() - 1);
//                Order.setCoupon(coupon);
//            } else {
//                throw throwException.Global("The total price of the order must be at least " + coupon.getMinOrderValue() + "$ to apply the coupon with code " + coupon.getCode(), 400);
//            }
//            Order.setTotalPriceAfterDiscount(flatAfterDiscount + "$");
//            payment = payment_Service.payOrder(new Wallet_Create(account.getId(), flatAfterDiscount, WalletType.WITHDRAW), orderCreate.method());
//        } else {
//            Order.setTotalPriceAfterDiscount(sum + "$");
//            payment = payment_Service.payOrder(new Wallet_Create(account.getId(), sum, WalletType.WITHDRAW), orderCreate.method());
//        }
//
//        payment.setOrder(Order);
//        payment.setAccount(account);
//
//        Order.setName(orderCreate.name());
//        Order.setPhoneNumber(orderCreate.number());
//        Order.setAccount(account);
//        Order.setStatus(OrderStatus.PENDING);
//        Order.setAddress(orderCreate.address());
//        Order.setCart(cart);
//        Order.setTotalPriceBeforeDiscount(sum + "$");
//        Order.setPayment(payment);
//        Order.setPaidOrNo(payment.getPaidOrNo());
//
//        OrderWithProductsNotFound orderWithProductsNotFound = new OrderWithProductsNotFound();
//        orderWithProductsNotFound.setOrder(toOrder_R(order_Repo.save(Order)));
//        orderWithProductsNotFound.setNonProducts(nonProducts);
//
//        account.getOrders().add(Order);
//        account_Repo.save(account);
//        return orderWithProductsNotFound;
//    }
//
//
//    @Transactional
//    @PreAuthorize("@securityAuth.isOwner(#order_DeleteProduct.accountId)")
//    public Order_R DeleteProductFromOrder(Order_DeleteProduct order_DeleteProduct) {
//        Order Order = account_Repo.findById(order_DeleteProduct.accountId()).get()
//                .getOrders().stream().filter(o -> o.getId().equals(order_DeleteProduct.orderId())).findFirst().orElseThrow(
//                        () -> throwException.Global("Order with id " + order_DeleteProduct.orderId() + " not found for account with id " + order_DeleteProduct.accountId(), 404));
//
//
//        if (Order.getDeleteItem() == 0) {
//            Order.setDeleteItem(1);
//        } else {
//            throw throwException.Global("You can't delete more than one item from the order but you can cancel the order and create a new one without the item you want to delete or You can refuse to accept the product when you receive the order.", 400);
//        }
//
//        OrderItem orderItem = Order.getOrderItems().stream().filter(oi -> oi.getProduct().getId().equals(order_DeleteProduct.productId())).findFirst().orElseThrow(() -> throwException.Global("Product with id " + order_DeleteProduct.productId() + " not found in order with id " + order_DeleteProduct.orderId(), 404));
//        Order.getOrderItems().remove(orderItem);
//        orderItem.getProduct().setStock(orderItem.getProduct().getStock() + orderItem.getQuantity());
//
//
//        Coupon coupon = Order.getCoupon();
//        double TpBeforeDis = Double.parseDouble(Order.getTotalPriceBeforeDiscount().replace("$", ""));
//        if (coupon != null) {
//            if (TpBeforeDis >= coupon.getMinOrderValue()) {
//                if (Objects.equals(coupon.getDiscountType(), DiscountType.PERCENTAGE)) {
//                    Order.setTotalPriceBeforeDiscount(TpBeforeDis - orderItem.getPriceAtOrder() + "$");
//                    double Tp = TpBeforeDis - orderItem.getPriceAtOrder();
//                    Order.setTotalPriceAfterDiscount((Tp - (Tp * coupon.getDiscountValue() / 100)) + "$");
//                } else {
//                    Order.setTotalPriceBeforeDiscount(TpBeforeDis - orderItem.getPriceAtOrder() + "$");
//                    double Tp = TpBeforeDis - orderItem.getPriceAtOrder();
//                    Order.setTotalPriceAfterDiscount((Tp - coupon.getDiscountValue()) + "$");
//                }
//            } else {
//                throw throwException.Global("The total price of the order must be at least " + coupon.getMinOrderValue() + "$ to apply the coupon with code " + coupon.getCode(), 400);
//            }
//        }
//
//        Order.setTotalPriceBeforeDiscount((TpBeforeDis - orderItem.getPriceAtOrder()) + "$");
//        product_Repo.save(orderItem.getProduct());
//        return toOrder_R(order_Repo.save(Order));
//    }
//
//
//
//    @Transactional
//    @PreAuthorize("@securityAuth.isAdmin()")
//    public String DeleteOrderCancelled() {
//        for (Order order : order_Repo.findAll()) {
//            if (order.getStatus().equals(OrderStatus.CANCELLED)) {
//                order_Repo.delete(order);
//            }
//        }
//        return "All cancelled orders have been deleted";
//    }
//
//
//    private Order_R toOrder_R(Order order) {
//        return new Order_R(
//                order.getId(),
//                order.getName(),
//                order.getPhoneNumber(),
//                order.getTotalPriceBeforeDiscount(),
//                order.getDiscount(),
//                order.getTotalPriceAfterDiscount(),
//                order.getAddress(),
//                order.getStatus(),
//                order.getPaidOrNo(),
//                order.getDateOrder(),
//                order.getAccount().getId(),
//                order.getAccount().getUsername(),
//                order.getCoupon() != null ? order.getCoupon().getCode() : null,
//                order.getOrderItems().stream()
//                        .map(item -> new OrderItem_R(
//                                item.getId(),
//                                item.getProduct().getId(),
//                                item.getProduct().getName(),
//                                item.getProduct().getPrice(),
//                                item.getQuantity()
//                        ))
//                        .toList()
//        );
//    }
//
//
}