package com.example.finance_backend.repository;

import com.example.finance_backend.entity.Transaction;
import com.example.finance_backend.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findAllByDeletedFalse(Pageable pageable);

    Optional<Transaction> findByIdAndDeletedFalse(Long id);

    // Dashboard aggregates

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.deleted = false AND t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.deleted = false AND t.type = :type GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumByCategory(@Param("type") TransactionType type);

    @Query("SELECT t FROM Transaction t WHERE t.deleted = false ORDER BY t.transactionDate DESC, t.createdAt DESC")
    List<Transaction> findRecentActivity(Pageable pageable);

    // Monthly / Weekly trends

    @Query("""
        SELECT YEAR(t.transactionDate), MONTH(t.transactionDate), t.type, SUM(t.amount)
        FROM Transaction t
        WHERE t.deleted = false
          AND t.transactionDate >= :from
        GROUP BY YEAR(t.transactionDate), MONTH(t.transactionDate), t.type
        ORDER BY YEAR(t.transactionDate), MONTH(t.transactionDate)
        """)
    List<Object[]> monthlyTrends(@Param("from") LocalDate from);

    @Query(value = """
    	    SELECT WEEK(t.transaction_date) as week_num, t.type, SUM(t.amount)
    	    FROM transactions t
    	    WHERE t.deleted = false
    	      AND t.transaction_date >= :from
    	    GROUP BY WEEK(t.transaction_date), t.type
    	    ORDER BY WEEK(t.transaction_date)
    	    """, nativeQuery = true)
    	List<Object[]> weeklyTrends(@Param("from") LocalDate from);
    // Advanced filtering (for the list endpoint)

    @Query("""
        SELECT t FROM Transaction t
        WHERE t.deleted = false
          AND (:type IS NULL OR t.type = :type)
          AND (:category IS NULL OR LOWER(t.category) LIKE LOWER(CONCAT('%', :category, '%')))
          AND (:from IS NULL OR t.transactionDate >= :from)
          AND (:to IS NULL OR t.transactionDate <= :to)
        ORDER BY t.transactionDate DESC
        """)
    Page<Transaction> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            Pageable pageable
    );
}
