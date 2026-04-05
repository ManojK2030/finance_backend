package com.example.finance_backend.service;

import com.example.finance_backend.dto.TransactionRequest;
import com.example.finance_backend.dto.TransactionResponse;
import com.example.finance_backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface TransactionService {
    TransactionResponse create(TransactionRequest request, String username);
    TransactionResponse getById(Long id);
    Page<TransactionResponse> getAll(TransactionType type, String category, LocalDate from, LocalDate to, Pageable pageable);
    TransactionResponse update(Long id, TransactionRequest request, String username);
    void delete(Long id, String username);
}
