package com.booknest.wallet.service;

import com.booknest.wallet.dto.*;
import java.util.List;

public interface WalletService {
    WalletDTO createWallet(Long userId);
    WalletDTO getWallet(Long userId);
    WalletDTO deposit(Long userId, AddMoneyRequest request);
    WalletDTO deduct(Long userId, DeductRequest request);
    List<StatementDTO> getStatements(Long userId);
}
