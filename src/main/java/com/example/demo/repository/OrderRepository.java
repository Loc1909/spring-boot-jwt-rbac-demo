package com.example.demo.repository;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {
    List<Order> findByEmployee_Id(int employeeId);

    @Query("SELECT new com.example.demo.entity.OrderDetails(o.id, o.orderDate, e.id, e.lastname, e.firstname) " +
            "FROM Order o " +
            "JOIN o.employee e " +
            "WHERE e.id = :employeeId")
    List<OrderDetails> findAllOrdersWithEmployeeDetails(int employeeId);
}
