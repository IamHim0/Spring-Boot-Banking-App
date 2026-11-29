package com.cfkiatong.springbootbankingapp.controller;

import com.cfkiatong.springbootbankingapp.dto.TransactionType;
import com.cfkiatong.springbootbankingapp.dto.request.TransactionRequest;
import com.cfkiatong.springbootbankingapp.dto.response.AccountResponse;
import com.cfkiatong.springbootbankingapp.dto.request.ChangeAccountOwnerRequest;
import com.cfkiatong.springbootbankingapp.dto.response.BalanceResponse;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.exception.business.NoTargetAccountException;
import com.cfkiatong.springbootbankingapp.services.AccountService;
import com.cfkiatong.springbootbankingapp.services.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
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

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<TransactionResponse>> getAccountTransactions(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId) {
        return ResponseEntity.ok(transactionService.getAccountTransactions(UUID.fromString(userDetails.getUsername()), accountId));
    }

    @PatchMapping("/{accountId}")
    public ResponseEntity<AccountResponse> changeAccountOwner(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId, @Valid @RequestBody ChangeAccountOwnerRequest changeAccountOwnerRequest) {
        return ResponseEntity.ok(accountService.changeAccountOwner(UUID.fromString(userDetails.getUsername()), accountId, changeAccountOwnerRequest));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId) {
        accountService.deleteAccount(UUID.fromString(userDetails.getUsername()), accountId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId) {
        BalanceResponse balanceResponse = transactionService.getBalance(UUID.fromString(userDetails.getUsername()), accountId);

        return ResponseEntity.ok(balanceResponse);
    }

//    @PostMapping("/{accountId}/transaction")
//    public ResponseEntity<BalanceResponse> makeTransaction(
//            @AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId,
//            @Valid @RequestBody TransactionRequest transactionRequest) {
//        BalanceResponse transactionResponse = transactionService.makeTransaction(UUID.fromString(userDetails.getUsername()), accountId, transactionRequest);
//
//        return ResponseEntity.ok(transactionResponse);
//    }

    @PostMapping("/{accountId}/transaction")
    public ResponseEntity<TransactionResponse> makeTransaction(
            @AuthenticationPrincipal UserDetails userDetails, @PathVariable UUID accountId,
            @Valid @RequestBody TransactionRequest transactionRequest){
        TransactionResponse transactionResponse = transactionService.makeTransaction(UUID.fromString(userDetails.getUsername()), accountId, transactionRequest);

        return ResponseEntity.created(URI.create("api/v1/users/me/accounts/" + accountId.toString() + "/transaction/" + transactionResponse.transactionId())).body(transactionResponse);
    }
}