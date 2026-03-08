package com.eshoppingzone.wallet.service.impl;

import com.eshoppingzone.wallet.dto.TopUpRequest;
import com.eshoppingzone.wallet.dto.TransactionResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;
import com.eshoppingzone.wallet.entity.Transaction;
import com.eshoppingzone.wallet.entity.TransactionType;
import com.eshoppingzone.wallet.entity.Wallet;
import com.eshoppingzone.wallet.exception.InsufficientBalanceException;
import com.eshoppingzone.wallet.exception.ResourceNotFoundException;
import com.eshoppingzone.wallet.repository.TransactionRepository;
import com.eshoppingzone.wallet.repository.WalletRepository;
import com.eshoppingzone.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getWallet(String customerEmail) {
        Wallet wallet = walletRepository.findByCustomerEmail(customerEmail)
                .orElseGet(() -> createWalletEntity(customerEmail));
        return mapToResponse(wallet);
    }

    @Override
    public WalletResponse createWallet(String customerEmail) {
        Wallet wallet = createWalletEntity(customerEmail);
        return mapToResponse(wallet);
    }

    @Override
    public WalletResponse topUp(String customerEmail, TopUpRequest request) {
        log.info("Processing top-up of {} for customer: {}", request.getAmount(), customerEmail);

        Wallet wallet = walletRepository.findByCustomerEmail(customerEmail)
                .orElseGet(() -> createWalletEntity(customerEmail));

        BigDecimal newBalance = wallet.getBalance().add(request.getAmount());
        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.CREDIT)
                .amount(request.getAmount())
                .description(request.getDescription() != null ? request.getDescription() : "Wallet top-up")
                .balanceAfter(newBalance)
                .build();
        transactionRepository.save(transaction);

        log.info("Top-up successful. New balance: {}", newBalance);
        return mapToResponse(wallet);
    }

    @Override
    public WalletResponse debit(String customerEmail, BigDecimal amount, String description, String referenceId) {
        log.info("Processing debit of {} for customer: {}", amount, customerEmail);

        Wallet wallet = walletRepository.findByCustomerEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient wallet balance");
        }

        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        wallet.setBalance(newBalance);
        wallet = walletRepository.save(wallet);

        // Record transaction
        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .type(TransactionType.DEBIT)
                .amount(amount)
                .description(description)
                .referenceId(referenceId)
                .balanceAfter(newBalance)
                .build();
        transactionRepository.save(transaction);

        log.info("Debit successful. New balance: {}", newBalance);
        return mapToResponse(wallet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(String customerEmail) {
        Wallet wallet = walletRepository.findByCustomerEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId()).stream()
                .map(this::mapTransactionToResponse)
                .collect(Collectors.toList());
    }

    private Wallet createWalletEntity(String customerEmail) {
        Wallet wallet = Wallet.builder()
                .customerEmail(customerEmail)
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .active(true)
                .build();
        return walletRepository.save(wallet);
    }

    private WalletResponse mapToResponse(Wallet wallet) {
        return WalletResponse.builder()
                .id(wallet.getId())
                .customerEmail(wallet.getCustomerEmail())
                .balance(wallet.getBalance())
                .currency(wallet.getCurrency())
                .createdAt(wallet.getCreatedAt())
                .build();
    }

    private TransactionResponse mapTransactionToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .referenceId(transaction.getReferenceId())
                .balanceAfter(transaction.getBalanceAfter())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}

