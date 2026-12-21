package com.cfkiatong.springbootbankingapp.controller;

import com.cfkiatong.springbootbankingapp.dto.AccountStatus;
import com.cfkiatong.springbootbankingapp.dto.request.TransactionRequest;
import com.cfkiatong.springbootbankingapp.dto.request.UpdateAccountStatusRequest;
import com.cfkiatong.springbootbankingapp.dto.response.AccountResponse;
import com.cfkiatong.springbootbankingapp.dto.request.ChangeAccountOwnerRequest;
import com.cfkiatong.springbootbankingapp.dto.response.BalanceResponse;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.services.AccountService;
import com.cfkiatong.springbootbankingapp.services.TransactionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/users/me/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@AuthenticationPrincipal UserDetails userDetails) {
        AccountResponse accountResponse = accountService.createAccount(UUID.fromString(userDetails.getUsername()));

        return ResponseEntity.created(URI.create("/api/v1/users/me/accounts/" + accountResponse.accountId())).body(accountResponse);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId) {
        AccountResponse accountResponse = accountService.getAccount(UUID.fromString(userDetails.getUsername()), accountId);

        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/{accountId}/transactions/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransaction(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId, @PathVariable UUID transactionId) {
        return ResponseEntity.ok(transactionService.getAccountTransaction(UUID.fromString(userDetails.getUsername()), accountId, transactionId));
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<PagedModel<TransactionResponse>> getAccountTransactions(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId, @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> page = transactionService.getAccountTransactions(UUID.fromString(userDetails.getUsername()), accountId, pageable);

        return ResponseEntity.ok(new PagedModel<>(page));
    }

    @PatchMapping("/{accountId}")
    public ResponseEntity<AccountResponse> changeAccountOwner(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId, @Valid @RequestBody ChangeAccountOwnerRequest changeAccountOwnerRequest) {
        return ResponseEntity.ok(accountService.changeAccountOwner(UUID.fromString(userDetails.getUsername()), accountId, changeAccountOwnerRequest));
    }

    @PatchMapping("/{accountId}/status")
    public ResponseEntity<AccountResponse> updateAccountStatus(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId, @Valid @RequestBody UpdateAccountStatusRequest updateAccountStatusRequest) {
        return ResponseEntity.ok(accountService.updateAccountStatus(UUID.fromString(userDetails.getUsername()), accountId, updateAccountStatusRequest));
    }

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId) {
        BalanceResponse balanceResponse = accountService.getBalance(UUID.fromString(userDetails.getUsername()), accountId);

        return ResponseEntity.ok(balanceResponse);
    }

    @PostMapping("/{accountId}/transactions")
    public ResponseEntity<TransactionResponse> makeTransaction(
            @AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId,
            @Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = transactionService.makeTransaction(UUID.fromString(userDetails.getUsername()), accountId, transactionRequest);

        return ResponseEntity.created(URI.create("/api/v1/users/me/accounts/" + accountId.toString() + "/transactions/" + transactionResponse.transactionId())).body(transactionResponse);
    }
}