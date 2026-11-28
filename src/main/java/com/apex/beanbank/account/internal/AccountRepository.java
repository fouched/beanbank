package com.apex.beanbank.account.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface AccountRepository extends JpaRepository<Account, UUID> {

    boolean existsByUserId(UUID userId);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findAllByUserId(UUID userId);

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findAllByUserEmailIgnoreCase(String email);

    Page<Account> findAll(Pageable pageable);
}
