package test.account.service;

import test.account.dto.WalletRequestDto;

import java.math.BigDecimal;
import java.util.UUID;

public interface AccountService {

    void createBankingOperation(WalletRequestDto walletRequestDto);

    BigDecimal findWalletById(UUID id);
}
