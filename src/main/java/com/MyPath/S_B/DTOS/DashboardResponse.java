package com.MyPath.S_B.DTOS;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class DashboardResponse {
    private Overview overview;
    private List<SalesData> sales;
    private List<OrderStatusData> orderStatuses;
    private List<RecentOrder> recentOrders;
    private List<TopProductDTO> topProducts;
    private List<LowStockProduct> lowStockProducts;

    @Data
    public static class Overview {
        private Long totalRevenue;
        private Long totalOrders;
        private Long totalProducts;
        private Long totalCustomers;
        private Long totalStock;
        private Long lowStockCount;
    }

    @Data
    public static class SalesData {
        private LocalDate date;
        private Long revenue;
    }

    @Data
    public static class OrderStatusData {
        private String status;
        private Long count;
    }

    @Data
    public static class RecentOrder {
        private UUID id;
        private String customerName;
        private Long totalAmount;
        private String orderStatus;
        private String payment;
        private LocalDateTime date;
    }


    @Data
    public static class LowStockProduct {
        private UUID id;
        private String name;
        private int stock;
    }
}