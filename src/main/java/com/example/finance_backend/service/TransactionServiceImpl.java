package com.example.finance_backend.service;

import com.example.finance_backend.dto.TransactionRequest;
import com.example.finance_backend.dto.TransactionResponse;
import com.example.finance_backend.entity.Transaction;
import com.example.finance_backend.entity.User;
import com.example.finance_backend.enums.TransactionType;
import com.example.finance_backend.exception.ResourceNotFoundException;
import com.example.finance_backend.repository.TransactionRepository;
import com.example.finance_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService{
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TransactionResponse create(TransactionRequest request, String username) {
        User user = loadUser(username);

        Transaction tx = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory().trim())
                .transactionDate(request.getTransactionDate())
                .notes(request.getNotes())
                .createdBy(user)
                .deleted(false)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("Transaction created: id={} type={} amount={} by={}", saved.getId(), saved.getType(), saved.getAmount(), username);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id) {
        return toResponse(findActiveById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAll(
            TransactionType type, String category, LocalDate from, LocalDate to, Pageable pageable) {
        return transactionRepository
                .findWithFilters(type, category, from, to, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request, String username) {
        Transaction tx = findActiveById(id);

        tx.setAmount(request.getAmount());
        tx.setType(request.getType());
        tx.setCategory(request.getCategory().trim());
        tx.setTransactionDate(request.getTransactionDate());
        tx.setNotes(request.getNotes());

        log.info("Transaction updated: id={} by={}", id, username);
        return toResponse(transactionRepository.save(tx));
    }

    @Override
    @Transactional
    public void delete(Long id, String username) {
        Transaction tx = findActiveById(id);
        tx.setDeleted(true);           // soft delete — never removed from DB
        transactionRepository.save(tx);
        log.info("Transaction soft-deleted: id={} by={}", id, username);
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private Transaction findActiveById(Long id) {
        return transactionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
    }

    private User loadUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    TransactionResponse toResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .amount(tx.getAmount())
                .type(tx.getType())
                .category(tx.getCategory())
                .transactionDate(tx.getTransactionDate())
                .notes(tx.getNotes())
                .createdBy(tx.getCreatedBy().getUsername())
                .createdAt(tx.getCreatedAt())
                .updatedAt(tx.getUpdatedAt())
                .build();
    }
}
