package test.account.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import test.account.dto.WalletRequestDto;
import test.account.service.AccountService;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping(path = "api/v1")
@RequiredArgsConstructor
@Validated
@Slf4j
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/wallet")
    @ResponseStatus(HttpStatus.OK)
    public void createBankingOperation(@RequestBody @Valid WalletRequestDto walletRequestDto) {
        log.info("Получен запрос на выполнение банковской операции по кошельку: [ {} ]",
                walletRequestDto);
        accountService.createBankingOperation(walletRequestDto);
    }

    @GetMapping("wallets/{WALLET_UUID}")
    @ResponseStatus(HttpStatus.OK)
    public BigDecimal findWalletById(@PathVariable("WALLET_UUID") UUID id) {
        log.info("Получен запрос на получения баланса кошелька с id: [ {} ]", id);
        return accountService.findWalletById(id);
    }
}
