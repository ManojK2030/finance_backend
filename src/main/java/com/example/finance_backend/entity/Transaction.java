package com.example.finance_backend.entity;

import com.example.finance_backend.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.time.LocalDateTime;


@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_tx_type", columnList = "type"),
        @Index(name = "idx_tx_category", columnList = "category"),
        @Index(name = "idx_tx_date", columnList = "transactionDate"),
        @Index(name = "idx_tx_deleted", columnList = "deleted")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, precision = 15, scale = 2)
	    private BigDecimal amount;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private TransactionType type;

	    @Column(nullable = false, length = 100)
	    private String category;

	    @Column(nullable = false)
	    private LocalDate transactionDate;

	    @Column(length = 500)
	    private String notes;

	    //soft-delete: records are never permanently removed from the DB.
	    @Column(nullable = false)
	    @Builder.Default
	    private boolean deleted = false;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "created_by_id", nullable = false)
	    private User createdBy;

	    @CreationTimestamp
	    @Column(updatable = false)
	    private LocalDateTime createdAt;

	    @UpdateTimestamp
	    private LocalDateTime updatedAt;
	}