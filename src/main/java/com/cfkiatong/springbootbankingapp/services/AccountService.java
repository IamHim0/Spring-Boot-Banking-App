package com.cfkiatong.springbootbankingapp.services;

import com.cfkiatong.springbootbankingapp.dto.AccountStatus;
import com.cfkiatong.springbootbankingapp.dto.Role;
import com.cfkiatong.springbootbankingapp.dto.request.UpdateAccountStatusRequest;
import com.cfkiatong.springbootbankingapp.dto.response.AccountResponse;
import com.cfkiatong.springbootbankingapp.dto.request.ChangeAccountOwnerRequest;
import com.cfkiatong.springbootbankingapp.dto.Mapper;
import com.cfkiatong.springbootbankingapp.dto.response.BalanceResponse;
import com.cfkiatong.springbootbankingapp.entity.Account;
import com.cfkiatong.springbootbankingapp.entity.UserEntity;
import com.cfkiatong.springbootbankingapp.exception.ForbiddenException;
import com.cfkiatong.springbootbankingapp.exception.business.AccountNotFoundException;
import com.cfkiatong.springbootbankingapp.exception.business.ResourceStateException;
import com.cfkiatong.springbootbankingapp.exception.business.UserNotFoundException;
import com.cfkiatong.springbootbankingapp.repository.AccountRepository;
import com.cfkiatong.springbootbankingapp.repository.UserEntityRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Locale;
import java.util.UUID;

@Service
public class  AccountService {

    private final AccountRepository accountRepository;
    private final UserEntityRepository userEntityRepository;
    private final Mapper mapper;

    public AccountService(AccountRepository accountRepository, UserEntityRepository userEntityRepository, Mapper mapper) {
        this.accountRepository = accountRepository;
        this.userEntityRepository = userEntityRepository;
        this.mapper = mapper;
    }

    public AccountResponse createAccount(UUID ownerId) {
        UserEntity accountOwner = userEntityRepository.findById(ownerId).orElseThrow(UserNotFoundException::new);

        Account account = new Account(accountOwner);

        accountRepository.save(account);

        return mapper.mapToAccountResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID ownerId, UUID accountId) {
        Account account = accountRepository.findById(accountId).orElseThrow(()  -> new AccountNotFoundException(accountId));
        assertAccountOwner(ownerId, account);


        return mapper.mapToAccountResponse(account);
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(UUID ownerId, UUID accountId) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        assertAccountOwner(ownerId, account);


        return mapper.mapToBalanceResponse(account);
    }

    @Transactional
    public AccountResponse changeAccountOwner(UUID ownerId, UUID accountId, ChangeAccountOwnerRequest changeAccountOwnerRequest) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
        assertAccountOwner(ownerId, account);
        account.assertActive();


        UserEntity newOwner = userEntityRepository.
                findByUsername(
                        changeAccountOwnerRequest.newAccountOwner())
                .orElseThrow(() -> new UserNotFoundException(changeAccountOwnerRequest.newAccountOwner()));

        UUID newOwnerId = newOwner.getUserId();

        if (ownerId.equals(newOwnerId)) {
            throw new ResourceStateException("New owner must be different from current owner");
        }

        account.setAccountOwner(newOwner);

        return mapper.mapToAccountResponse(account);
    }

    @Transactional
    public AccountResponse updateAccountStatus(UUID ownerId,  UUID accountId, UpdateAccountStatusRequest updateAccountStatusRequest) {
        assertAccountOwner(ownerId, accountId);
        Account account = lockAccount(accountId);

        account.updateStatus(Role.USER,  updateAccountStatusRequest.newAccountStatus());

        return mapper.mapToAccountResponse(account);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AccountResponse adminUpdateAccountStatus(UUID accountId, UpdateAccountStatusRequest updateAccountStatusRequest) {
        Account account = lockAccount(accountId);

        account.updateStatus(Role.ADMIN,  updateAccountStatusRequest.newAccountStatus());

        return mapper.mapToAccountResponse(account);
    }

    public void assertAccountOwner(UUID ownerId, Account account) {
        if(!account.getAccountOwner().getUserId().equals(ownerId)) {
            throw new AccountNotFoundException(account.getId());
        }
    }

    public void assertAccountOwner(UUID ownerId, UUID accountId) {
        if(!accountRepository.existsByIdAndAccountOwner_UserId(accountId, ownerId)) {
            throw new AccountNotFoundException(accountId);
        }
    }

    public Account lockAccount(UUID accountId){
        return accountRepository.findByIdForUpdate(accountId).
                orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}