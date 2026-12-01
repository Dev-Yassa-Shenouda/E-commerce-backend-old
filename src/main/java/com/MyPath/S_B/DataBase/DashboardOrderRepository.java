package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Order.Order;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface DashboardOrderRepository extends JpaRepository<Order, UUID> {



}