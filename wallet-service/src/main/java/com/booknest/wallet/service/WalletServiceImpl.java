package com.booknest.wallet.service;

import com.booknest.wallet.dto.*;
import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.repository.StatementRepository;
import com.booknest.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final StatementRepository statementRepository;

    @Override
    @Transactional
    public WalletDTO createWallet(Long userId) {
        if (walletRepository.findByUserId(userId).isPresent()) {
            throw new RuntimeException("Wallet already exists for user: " + userId);
        }
        Wallet wallet = Wallet.builder()
                .userId(userId)
                .currentBalance(BigDecimal.ZERO)
                .build();
        wallet = walletRepository.save(wallet);
        return toDTO(wallet);
    }

    @Override
    public WalletDTO getWallet(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Wallet newWallet = Wallet.builder()
                            .userId(userId)
                            .currentBalance(BigDecimal.ZERO)
                            .build();
                    return walletRepository.save(newWallet);
                });
        return toDTO(wallet);
    }

    @Override
    @Transactional
    public WalletDTO deposit(Long userId, AddMoneyRequest request) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseGet(() -> walletRepository.save(Wallet.builder()
                        .userId(userId)
                        .currentBalance(BigDecimal.ZERO)
                        .build()));

        wallet.setCurrentBalance(wallet.getCurrentBalance().add(request.getAmount()));
        wallet = walletRepository.save(wallet);

        Statement statement = Statement.builder()
                .walletId(wallet.getWalletId())
                .transactionType(Statement.TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .remarks(request.getRemarks() != null ? request.getRemarks() : "Wallet top-up")
                .build();
        statementRepository.save(statement);

        return toDTO(wallet);
    }

    @Override
    @Transactional
    public WalletDTO deduct(Long userId, DeductRequest request) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user: " + userId));

        if (wallet.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance. Current: ₹" + wallet.getCurrentBalance()
                    + ", Required: ₹" + request.getAmount());
        }

        wallet.setCurrentBalance(wallet.getCurrentBalance().subtract(request.getAmount()));
        wallet = walletRepository.save(wallet);

        Statement statement = Statement.builder()
                .walletId(wallet.getWalletId())
                .transactionType(Statement.TransactionType.WITHDRAW)
                .amount(request.getAmount())
                .orderId(request.getOrderId())
                .remarks(request.getRemarks() != null ? request.getRemarks() : "Payment deduction")
                .build();
        statementRepository.save(statement);

        return toDTO(wallet);
    }

    @Override
    public List<StatementDTO> getStatements(Long userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user: " + userId));
        return statementRepository.findByWalletIdOrderByDateTimeDesc(wallet.getWalletId())
                .stream().map(this::toStatementDTO).collect(Collectors.toList());
    }

    private WalletDTO toDTO(Wallet wallet) {
        return WalletDTO.builder()
                .walletId(wallet.getWalletId())
                .userId(wallet.getUserId())
                .currentBalance(wallet.getCurrentBalance())
                .build();
    }

    private StatementDTO toStatementDTO(Statement s) {
        return StatementDTO.builder()
                .statementId(s.getStatementId())
                .walletId(s.getWalletId())
                .transactionType(s.getTransactionType().name())
                .amount(s.getAmount())
                .dateTime(s.getDateTime())
                .orderId(s.getOrderId())
                .remarks(s.getRemarks())
                .build();
    }
}
