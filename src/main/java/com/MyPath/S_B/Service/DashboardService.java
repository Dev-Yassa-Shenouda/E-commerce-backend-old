package com.MyPath.S_B.Service;

import com.MyPath.S_B.DTOS.DashboardResponse;
import com.MyPath.S_B.DTOS.TopProductDTO;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.CartItems_Repo;
import com.MyPath.S_B.DataBase.Order_Repo;
import com.MyPath.S_B.DataBase.Product_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import com.MyPath.S_B.Entity.Enum.Role;
import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Entity.Products.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final int LOW_STOCK_LIMIT = 5;
    private final Product_Repo product_repo;
    private final Account_Repo account_repo;
    private final Order_Repo order_repo;
    private final CartItems_Repo cartItem_repo;

    public DashboardResponse getDashboardData() {
        DashboardResponse response = new DashboardResponse();
        response.setOverview(getOverview());
        response.setSales(getSalesData());
        response.setOrderStatuses(getOrderStatuses());
        response.setRecentOrders(getRecentOrders());
        response.setTopProducts(getTopProducts());
        response.setLowStockProducts(getLowStockProducts());
        return response;
    }


    // ================= OVERVIEW =================

    private DashboardResponse.Overview getOverview() {
        DashboardResponse.Overview overview = new DashboardResponse.Overview();
        Long revenue = order_repo.calculateRevenue(PaidOrNo.PAID, OrderStatus.CANCELLED);
        overview.setTotalRevenue(revenue != null ? revenue : 0L);
        overview.setTotalOrders(order_repo.count());
        overview.setTotalProducts(product_repo.count());
        overview.setTotalCustomers(account_repo.countByRole(Role.USER));
        Long totalStock = product_repo.calculateTotalStock();
        overview.setTotalStock(totalStock != null ? totalStock : 0L);
        overview.setLowStockCount(product_repo.countByStockLessThanEqual(LOW_STOCK_LIMIT));
        return overview;
    }

    // ================= SALES CHART =================
    private List<DashboardResponse.SalesData> getSalesData() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        List<Order> orders = order_repo.findByDateBetweenAndPaymentAndOrderStatusNot(start, end, PaidOrNo.PAID, OrderStatus.CANCELLED);
        Map<LocalDate, Long> dailySales = new HashMap<>();
        // تجهيز الأيام السبعة، حتى الأيام التي لا توجد بها مبيعات
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            dailySales.put(date, 0L);
        }

        // تجميع الإيرادات حسب تاريخ الطلب
        for (Order order : orders) {
            if (order.getDate() == null ||
                    order.getTotalAmount() == null) {
                continue;
            }
            LocalDate orderDate = order.getDate().toLocalDate();
            dailySales.merge(orderDate, order.getTotalAmount(), Long::sum);
        }

        List<DashboardResponse.SalesData> result =
                new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            DashboardResponse.SalesData data = new DashboardResponse.SalesData();
            data.setDate(date);
            data.setRevenue(dailySales.get(date));
            result.add(data);
        }
        return result;
    }


    // ================= ORDER STATUSES =================

    private List<DashboardResponse.OrderStatusData> getOrderStatuses() {
        List<DashboardResponse.OrderStatusData> result = new ArrayList<>();
        for (OrderStatus status : OrderStatus.values()) {
            DashboardResponse.OrderStatusData data = new DashboardResponse.OrderStatusData();
            data.setStatus(status.name());
            data.setCount(order_repo.countByOrderStatus(status));
            result.add(data);
        }
        return result;
    }


    // ================= RECENT ORDERS =================
    private List<DashboardResponse.RecentOrder> getRecentOrders() {
        List<Order> orders = order_repo.findTop5ByOrderByDateDesc();
        return orders.stream().map(order -> {
            DashboardResponse.RecentOrder dto = new DashboardResponse.RecentOrder();
            dto.setId(order.getId());
            Account account = order.getAccount();
            dto.setCustomerName(account != null ? account.getUsername() : "Unknown");
            dto.setTotalAmount(order.getTotalAmount());
            dto.setOrderStatus(order.getOrderStatus() != null ? order.getOrderStatus().name() : "UNKNOWN");
            dto.setPayment(order.getPayment() != null ? order.getPayment().name() : "UNKNOWN");
            dto.setDate(order.getDate());
            return dto;
        }).collect(Collectors.toList());
    }

    // ================= TOP PRODUCTS =================
    private List<TopProductDTO> getTopProducts() {
        return cartItem_repo.findTopSellingProducts(PaidOrNo.PAID, OrderStatus.CANCELLED).stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    // ================= LOW STOCK =================
    private List<DashboardResponse.LowStockProduct> getLowStockProducts() {
        List<Product> products = product_repo.findTop5ByStockLessThanEqualOrderByStockAsc(LOW_STOCK_LIMIT);
        return products.stream().map(product -> {
                    DashboardResponse.LowStockProduct dto = new DashboardResponse.LowStockProduct();
                    dto.setId(product.getId());
                    dto.setName(product.getName());
                    dto.setStock(product.getStock());
                    return dto;
                })
                .collect(Collectors.toList());
    }

}

/*
 {
  "overview": {
    "totalRevenue": 0,
    "totalOrders": 0,
    "totalProducts": 0,
    "totalCustomers": 0,
    "totalStock": 0,
    "lowStockCount": 0
  },
  "sales": [
    {
      "date": "2026-11-02",
      "revenue": 0
    }
  ],
  "orderStatuses": [
    {
      "status": "PENDING",
      "count": 0
    }
  ],
  "recentOrders": [],
  "topProducts": [],
  "lowStockProducts": []
}*/