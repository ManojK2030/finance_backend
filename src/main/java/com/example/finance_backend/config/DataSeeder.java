package com.example.finance_backend.config;

import org.springframework.boot.ApplicationRunner;
import com.example.finance_backend.entity.Transaction;
import com.example.finance_backend.entity.User;
import com.example.finance_backend.enums.Role;
import com.example.finance_backend.enums.TransactionType;
import com.example.finance_backend.repository.TransactionRepository;
import com.example.finance_backend.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded — skipping.");
            return;
        }

        log.info("Seeding default users and sample data...");

        // ── Users ────────────────────────────────────────────────────
        User admin = userRepository.save(User.builder()
                .username("admin")
                .email("admin@zorvyn.com")
                .password(passwordEncoder.encode("Admin@1234"))
                .fullName("System Administrator")
                .role(Role.ADMIN)
                .active(true)
                .build());

        User analyst = userRepository.save(User.builder()
                .username("analyst")
                .email("analyst@zorvyn.com")
                .password(passwordEncoder.encode("Analyst@1234"))
                .fullName("Finance Analyst")
                .role(Role.ANALYST)
                .active(true)
                .build());

        userRepository.save(User.builder()
                .username("viewer")
                .email("viewer@zorvyn.com")
                .password(passwordEncoder.encode("Viewer@1234"))
                .fullName("Dashboard Viewer")
                .role(Role.VIEWER)
                .active(true)
                .build());

        // ── Sample transactions ──────────────────────────────────────
        List<Transaction> transactions = List.of(
                tx(new BigDecimal("85000.00"),  TransactionType.INCOME,  "Salary",        LocalDate.now().minusDays(2),  "Monthly salary",         admin),
                tx(new BigDecimal("12000.00"),  TransactionType.INCOME,  "Freelance",     LocalDate.now().minusDays(5),  "Web dev project",        analyst),
                tx(new BigDecimal("3200.00"),   TransactionType.EXPENSE, "Rent",          LocalDate.now().minusDays(1),  "Monthly rent",           admin),
                tx(new BigDecimal("1500.00"),   TransactionType.EXPENSE, "Utilities",     LocalDate.now().minusDays(3),  "Electricity and water",  admin),
                tx(new BigDecimal("4500.00"),   TransactionType.EXPENSE, "Groceries",     LocalDate.now().minusDays(4),  "Monthly groceries",      analyst),
                tx(new BigDecimal("25000.00"),  TransactionType.INCOME,  "Investments",   LocalDate.now().minusDays(10), "Stock dividends",        admin),
                tx(new BigDecimal("2200.00"),   TransactionType.EXPENSE, "Transport",     LocalDate.now().minusDays(6),  "Fuel and maintenance",   analyst),
                tx(new BigDecimal("800.00"),    TransactionType.EXPENSE, "Entertainment", LocalDate.now().minusDays(7),  "Streaming + dining",     admin),
                tx(new BigDecimal("5000.00"),   TransactionType.INCOME,  "Freelance",     LocalDate.now().minusMonths(1).minusDays(2), "Design project", analyst),
                tx(new BigDecimal("72000.00"),  TransactionType.INCOME,  "Salary",        LocalDate.now().minusMonths(1).minusDays(2), "Last month salary", admin)
        );
        transactionRepository.saveAll(transactions);

        log.info("Seeding complete.");
        log.info("-----------------------------------------------------");
        log.info("  Default credentials:");
        log.info("  ADMIN    → username: admin    password: Admin@1234");
        log.info("  ANALYST  → username: analyst  password: Analyst@1234");
        log.info("  VIEWER   → username: viewer   password: Viewer@1234");
        log.info("-----------------------------------------------------");
    }

    private Transaction tx(BigDecimal amount, TransactionType type, String category,
                           LocalDate date, String notes, User user) {
        return Transaction.builder()
                .amount(amount)
                .type(type)
                .category(category)
                .transactionDate(date)
                .notes(notes)
                .createdBy(user)
                .deleted(false)
                .build();
    }
}
