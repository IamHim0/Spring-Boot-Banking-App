package com.cfkiatong.springbootbankingapp.controller;

import com.cfkiatong.springbootbankingapp.dto.request.CreateUserRequest;
import com.cfkiatong.springbootbankingapp.dto.request.UpdateUserRequest;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.dto.response.UserResponse;
import com.cfkiatong.springbootbankingapp.exception.business.NoFieldUpdatedException;
import com.cfkiatong.springbootbankingapp.services.TransactionService;
import com.cfkiatong.springbootbankingapp.services.UserEntityService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/users")
public class UserEntityController {

    private final UserEntityService userEntityService;
    private final TransactionService transactionService;

    public UserEntityController(UserEntityService userEntityService, TransactionService transactionService) {

        this.userEntityService = userEntityService;
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest createUserRequest) {
        UserResponse userResponse = userEntityService.createUser(createUserRequest);

        return ResponseEntity.created(URI.create("api/v1/users/me/" + userResponse.username())).body(userResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getUser(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(userEntityService.getUser(UUID.fromString(userDetails.getUsername())));
    }


    @GetMapping("/me/transactions")
    public ResponseEntity<List<TransactionResponse>> getUserTransactions(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(transactionService.getUserTransactions(UUID.fromString(userDetails.getUsername())));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponse> updateUser(@AuthenticationPrincipal UserDetails userDetails, @RequestBody UpdateUserRequest updateUserRequest) {
        return ResponseEntity.ok(userEntityService.updateUser(UUID.fromString(userDetails.getUsername()), updateUserRequest));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteUser(@AuthenticationPrincipal UserDetails userDetails) {
        userEntityService.deleteUser(UUID.fromString(userDetails.getUsername()));

        return ResponseEntity.notFound().build();
    }

}