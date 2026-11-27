package com.cfkiatong.springbootbankingapp.services;

import com.cfkiatong.springbootbankingapp.dto.request.TransactionRequest;
import com.cfkiatong.springbootbankingapp.dto.response.BalanceResponse;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.entity.Account;
import com.cfkiatong.springbootbankingapp.dto.*;
import com.cfkiatong.springbootbankingapp.entity.Transaction;
import com.cfkiatong.springbootbankingapp.entity.UserEntity;
import com.cfkiatong.springbootbankingapp.exception.ForbiddenException;
import com.cfkiatong.springbootbankingapp.exception.business.AccountNotFoundException;
import com.cfkiatong.springbootbankingapp.exception.business.InsufficientBalanceException;
import com.cfkiatong.springbootbankingapp.exception.business.NoTargetAccountException;
import com.cfkiatong.springbootbankingapp.exception.business.SelfTransferException;
import com.cfkiatong.springbootbankingapp.repository.AccountRepository;
import com.cfkiatong.springbootbankingapp.repository.TransactionRepository;
import com.cfkiatong.springbootbankingapp.repository.UserEntityRepository;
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

    public TransactionService(UserEntityRepository userEntityRepository,
                              AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              Mapper mapper) {
        this.userEntityRepository = userEntityRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    private Account findAndValidateAccount(UUID ownerId, UUID accountId) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));

        if (!account.getAccountOwner().getUserId().equals(ownerId)) {
            throw new ForbiddenException();
        }
        return account;
    }

    public BalanceResponse getBalance(UUID ownerId, UUID accountId) {
        Account account = findAndValidateAccount(ownerId, accountId);

        return mapper.mapToBalanceResponse(account);
    }

    @Transactional
    public BalanceResponse makeTransaction(UUID ownerId, UUID accountId, TransactionRequest transactionRequest) {
        if (transactionRequest.type() == TransactionType.TRANSFER && transactionRequest.targetAccountId() == null) {
            throw new NoTargetAccountException();
        }

        TransactionType type = transactionRequest.type();

        Account account = findAndValidateAccount(ownerId, accountId);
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
                if(transactionRequest.targetAccountId().equals(account.getId())) {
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

        transactionRepository.save(transaction);

        return mapper.mapToBalanceResponse(account);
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
        Account account = findAndValidateAccount(ownerId, accountId);

        List<Transaction> transactions = transactionRepository.findBySourceAccount(accountId);
        transactions.addAll(transactionRepository.findByTargetAccount(accountId));

        return transactions.stream()
                .distinct()
                .map(t -> mapper.mapToTransactionDTO(t, Set.of(accountId)))
                .toList();
    }

}