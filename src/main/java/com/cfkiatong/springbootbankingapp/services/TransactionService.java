package com.cfkiatong.springbootbankingapp.services;

import com.cfkiatong.springbootbankingapp.dto.request.TransactionRequest;
import com.cfkiatong.springbootbankingapp.dto.response.TransactionResponse;
import com.cfkiatong.springbootbankingapp.entity.Account;
import com.cfkiatong.springbootbankingapp.dto.*;
import com.cfkiatong.springbootbankingapp.entity.Transaction;
import com.cfkiatong.springbootbankingapp.entity.UserEntity;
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

    @Transactional
    public TransactionResponse makeTransaction(UUID ownerId, UUID accountId, TransactionRequest transactionRequest) {
        TransactionType type = transactionRequest.type();

        Account source;
        Account target = null;


        if (type == TransactionType.TRANSFER) {
            if (transactionRequest.targetAccountId() == null) {
                throw new NoTargetAccountException();
            }

            if(accountId.equals(transactionRequest.targetAccountId())) {
                throw new SelfTransferException();
            }

            boolean sourceFirst = accountId.compareTo(transactionRequest.targetAccountId()) < 0;
            Account first = lockAccount(sourceFirst? accountId : transactionRequest.targetAccountId() );
            Account second = lockAccount(sourceFirst? transactionRequest.targetAccountId() : accountId);
            source = sourceFirst? first : second;
            target = sourceFirst? second : first;
        } else {
            source = lockAccount(accountId);
        }

        accountService.assertAccountOwner(ownerId, source);

        BigDecimal sourceBalanceBefore = source.getBalance();

        BigDecimal targetBalanceBefore = null;
        BigDecimal targetBalanceAfter = null;

        switch (type) {
            case WITHDRAWAL:
                source.withdraw(transactionRequest.amount());

                break;
            case DEPOSIT:
                source.deposit(transactionRequest.amount());

                break;
            case TRANSFER:
                source.withdraw(transactionRequest.amount());

                targetBalanceBefore = target.getBalance();

                target.deposit(transactionRequest.amount());
                targetBalanceAfter = target.getBalance();

                break;
        }

        Transaction transaction = new Transaction(
                LocalDateTime.now(),
                type,
                source.getId(),
                target != null? target.getId():null,
                transactionRequest.amount(),
                sourceBalanceBefore,
                source.getBalance(),
                targetBalanceBefore,
                targetBalanceAfter);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return mapper.mapToTransactionDTO(savedTransaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getAccountTransaction(UUID ownerId, UUID accountId, UUID transactionId) {
        accountService.findAndValidateAccount(ownerId, accountId);

        Transaction transaction = transactionRepository.findById(transactionId).
                filter(t -> accountId.equals(t.getSourceAccount())|| accountId.equals(t.getTargetAccount())).
                orElseThrow(() -> new TransactionNotFoundException(transactionId));

        return mapper.mapToTransactionDTO(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getUserTransactions(UUID ownerId) {
        UserEntity user = userEntityRepository.findById(ownerId).orElseThrow();

        List<Account> accounts = user.getAccounts();

        Set<UUID> accountIds = accounts.stream().map(Account::getId).collect(Collectors.toSet());

        List<Transaction> transactions = new ArrayList<>();

        for (UUID accountId : accountIds) {
            transactions.addAll(fetchAccountTransactionsFor(accountId));
        }

        return transactions.stream()
                .distinct()
                .map(t -> mapper.mapToTransactionDTO(t, accountIds))
                .toList();
    }

    private List<Transaction> fetchAccountTransactionsFor(UUID accountId) {
        List<Transaction> transactions = transactionRepository.findBySourceAccount(accountId);
        transactions.addAll(transactionRepository.findByTargetAccount(accountId));

        return transactions;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactions(UUID ownerId, UUID accountId) {
        accountService.findAndValidateAccount(ownerId, accountId);

        List<Transaction> transactions = fetchAccountTransactionsFor(accountId);

        return transactions.stream()
                .distinct()
                .map(t -> mapper.mapToTransactionDTO(t, Set.of(accountId)))
                .toList();
    }

    private Account lockAccount(UUID accountId){
        return accountRepository.findByIdForUpdate(accountId).
                orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}