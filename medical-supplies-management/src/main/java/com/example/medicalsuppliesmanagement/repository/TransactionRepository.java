package com.example.medical.repository;

import com.example.medical.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Thống kê xuất kho trong ngày
    @Query("SELECT t.supply.id, t.supply.name, SUM(t.amount) " +
            "FROM Transaction t " +
            "WHERE t.type = 'EXPORT' AND DATE(t.transactionDate) = CURRENT_DATE " +
            "GROUP BY t.supply.id, t.supply.name")
    List<Object[]> getDailyExportStatistics();

    // Thống kê vật tư xuất kho nhiều nhất
    @Query("SELECT t.supply.id, t.supply.name, SUM(t.amount) " +
            "FROM Transaction t " +
            "WHERE t.type = 'EXPORT' " +
            "GROUP BY t.supply.id, t.supply.name " +
            "ORDER BY SUM(t.amount) DESC")
    List<Object[]> getTopExportSupplies();
}