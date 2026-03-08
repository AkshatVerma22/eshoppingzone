package com.eshoppingzone.wallet.service;

import com.eshoppingzone.wallet.dto.TopUpRequest;
import com.eshoppingzone.wallet.dto.TransactionResponse;
import com.eshoppingzone.wallet.dto.WalletResponse;

import java.math.BigDecimal;
import java.util.List;

public interface WalletService {

    WalletResponse getWallet(String customerEmail);

    WalletResponse createWallet(String customerEmail);

    WalletResponse topUp(String customerEmail, TopUpRequest request);

    WalletResponse debit(String customerEmail, BigDecimal amount, String description, String referenceId);

    List<TransactionResponse> getTransactionHistory(String customerEmail);
}

