package test.account.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import test.account.dto.OperationType;
import test.account.dto.WalletRequestDto;
import test.account.exception.InsufficientFundsException;
import test.account.exception.NotFoundWalletException;
import test.account.model.Wallet;
import test.account.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    @Retryable(
            retryFor = {ObjectOptimisticLockingFailureException.class},
            maxAttempts = 5,
            backoff = @Backoff(delay = 50)
    )
    public void createBankingOperation(WalletRequestDto walletRequestDto) {
        Wallet wallet = findWalletInRepository(walletRequestDto.getId());
        Wallet updateWallet = validate(wallet, walletRequestDto);
        accountRepository.save(updateWallet);
        log.debug("Баланс кошелька c ID: [ {} ] успешно обновлен в базе данных", walletRequestDto.getId());
    }

    @Transactional(readOnly = true)
    @Override
    public BigDecimal findWalletById(UUID id) {
        Wallet wallet = findWalletInRepository(id);
        return wallet.getAmount();
    }

    private Wallet findWalletInRepository(UUID id) {
        log.debug("Получен запрос на поиск кошелька с ID: [ {} ]", id);
        Wallet wallet = accountRepository.findById(id).orElseThrow(() -> {
            log.error("Кошелек с ID: [ {} ] не найден", id);
            String error = String.format("Кошелек с ID [ %s ] не найден", id);
            return new NotFoundWalletException(error);
        });
        log.debug("Кошелек с ID: [ {} ] найден", id);
        return wallet;
    }

    private Wallet validate(Wallet wallet, WalletRequestDto walletRequestDto) {
        BigDecimal oldAmount = wallet.getAmount();
        BigDecimal withdraw = walletRequestDto.getAmount();
        if (walletRequestDto.getOperationType() == OperationType.DEPOSIT) {
            BigDecimal updateBalance = oldAmount.add(withdraw);
            wallet.setAmount(updateBalance);
            log.debug("Баланс кошелька увеличен. Было: [ {} ]. Стало: [ {} ]", oldAmount, updateBalance);
            return wallet;
        } else if (walletRequestDto.getOperationType() == OperationType.WITHDRAW) {
            if (oldAmount.compareTo(withdraw) < 0) {
                log.error("Недостаточно средств на кошельке. Баланс кошелька: [ {} ]. Сумма снятия: [ {} ]",
                        oldAmount, withdraw);
                String error = String.format("Недостаточно средств на кошельке. Баланс кошелька: [ %.2f ], " +
                        "Сумма снятия: [ %.2f ]", oldAmount, withdraw);
                throw new InsufficientFundsException(error);
            } else {
                BigDecimal updateBalance = oldAmount.subtract(withdraw);
                wallet.setAmount(updateBalance);
                log.debug("Баланс кошелька уменьшен. Было: [ {} ]. Стало: [ {} ]", oldAmount, updateBalance);
                return wallet;
            }
        } else {
            log.error("Передан неверный формат операции: [ {} ]", walletRequestDto.getOperationType());
            throw new IllegalArgumentException(String.format("Передан неверный формат операции: %s",
                    walletRequestDto.getOperationType()));
        }
    }
}
