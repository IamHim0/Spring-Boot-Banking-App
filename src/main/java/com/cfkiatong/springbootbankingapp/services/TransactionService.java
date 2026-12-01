package com.cfkiatong.springbootbankingapp.services;

import com.cfkiatong.springbootbankingapp.dto.request.TransactionRequest;
import com.cfkiatong.springbootbankingapp.dto.response.BalanceResponse;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.entity.Account;
import com.cfkiatong.springbootbankingapp.dto.*;
import com.cfkiatong.springbootbankingapp.entity.Transaction;
import com.cfkiatong.springbootbankingapp.entity.UserEntity;
import com.cfkiatong.springbootbankingapp.exception.ForbiddenException;
import com.cfkiatong.springbootbankingapp.exception.business.*;
import com.cfkiatong.springbootbankingapp.repository.AccountRepository;
import com.cfkiatong.springbootbankingapp.repository.TransactionRepository;
import com.cfkiatong.springbootbankingapp.repository.UserEntityRepository;
import jakarta.persistence.TransactionRequiredException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final UserEntityRepository userEntityRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Mapper mapper;
    private final AccountService accountService;

    public TransactionService(UserEntityRepository userEntityRepository,
                              AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              Mapper mapper,
                              AccountService accountService) {
        this.userEntityRepository = userEntityRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
        this.accountService = accountService;
    }

    public BalanceResponse getBalance(UUID ownerId, UUID accountId) {
        Account account = accountService.findAndValidateAccount(ownerId, accountId);

        return mapper.mapToBalanceResponse(account);
    }

    @Transactional
    public TransactionResponse makeTransaction(UUID ownerId, UUID accountId, TransactionRequest transactionRequest) {
        if (transactionRequest.type() == TransactionType.TRANSFER && transactionRequest.targetAccountId() == null) {
            throw new NoTargetAccountException();
        }

        TransactionType type = transactionRequest.type();

        Account account = accountService.findAndValidateAccount(ownerId, accountId);
        UUID targetAccId = null;

        BigDecimal sourceBalanceBefore = account.getBalance();

        BigDecimal targetBalanceBefore = null;
        BigDecimal targetBalanceAfter = null;

        Consumer<BigDecimal> withdraw = amount -> {
            if (account.getBalance().compareTo(transactionRequest.amount()) < 0) {
                throw new InsufficientBalanceException();
            }

            account.setBalance(account.getBalance().subtract(transactionRequest.amount()));
        };

        Consumer<Account> depositTo = (targetAccount) -> {
            targetAccount.setBalance(targetAccount.getBalance().add(transactionRequest.amount()));
        };

        switch (type) {
            case WITHDRAWAL:
                withdraw.accept(transactionRequest.amount());

                break;
            case DEPOSIT:
                depositTo.accept(account);

                break;
            case TRANSFER:
                if(transactionRequest.targetAccountId().equals(account.getId()) || accountId.equals(transactionRequest.targetAccountId())) {
                    throw new SelfTransferException();
                }

                withdraw.accept(transactionRequest.amount());

                Account targetAccount =
                        accountRepository.findById(transactionRequest.targetAccountId())
                                .orElseThrow(() -> new AccountNotFoundException(transactionRequest.targetAccountId()));
                targetAccId = targetAccount.getId();

                targetBalanceBefore = targetAccount.getBalance();

                depositTo.accept(targetAccount);
                targetBalanceAfter = targetAccount.getBalance();

                break;
        }

        Transaction transaction = new Transaction(
                LocalDateTime.now(),
                type,
                account.getId(),
                targetAccId,
                transactionRequest.amount(),
                sourceBalanceBefore,
                account.getBalance(),
                targetBalanceBefore,
                targetBalanceAfter);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return mapper.mapToTransactionDTO(savedTransaction);
    }

    public TransactionResponse getAccountTransaction(UUID ownerId, UUID accountId, UUID transactionId) {
        accountService.findAndValidateAccount(ownerId, accountId);

        Transaction transaction = transactionRepository.findById(transactionId).
                filter(t -> accountId.equals(t.getSourceAccount())|| accountId.equals(t.getTargetAccount())).
                orElseThrow(() -> new TransactionNotFoundException(transactionId));

        return mapper.mapToTransactionDTO(transaction);
    }

    public List<TransactionResponse> getUserTransactions(UUID ownerId) {
        UserEntity user = userEntityRepository.findById(ownerId).orElseThrow();

        List<Account> accounts = user.getAccounts();

        Set<UUID> accountIds = accounts.stream().map(Account::getId).collect(Collectors.toSet());

        List<Transaction> transactions = new ArrayList<>();

        for (UUID accountId : accountIds) {
            transactions.addAll(getAccountTransactions(accountId));
        }

        return transactions.stream()
                .distinct()
                .map(t -> mapper.mapToTransactionDTO(t, accountIds))
                .toList();
    }

    private List<Transaction> getAccountTransactions(UUID accountId) {
        List<Transaction> transactions = transactionRepository.findBySourceAccount(accountId);
        transactions.addAll(transactionRepository.findByTargetAccount(accountId));

        return transactions;
    }

    public List<TransactionResponse> getAccountTransactions(UUID ownerId, UUID accountId) {
        accountService.findAndValidateAccount(ownerId, accountId);

        List<Transaction> transactions = transactionRepository.findBySourceAccount(accountId);
        transactions.addAll(transactionRepository.findByTargetAccount(accountId));

        return transactions.stream()
                .distinct()
                .map(t -> mapper.mapToTransactionDTO(t, Set.of(accountId)))
                .toList();
    }

}