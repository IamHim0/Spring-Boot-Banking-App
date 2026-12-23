package com.cfkiatong.springbootbankingapp.entity;

import com.cfkiatong.springbootbankingapp.dto.AccountStatus;
import com.cfkiatong.springbootbankingapp.exception.business.InsufficientBalanceException;
import com.cfkiatong.springbootbankingapp.exception.business.ResourceStateException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;
    @ManyToOne
    @JoinColumn(name = "account_owner_user_id")
    private UserEntity accountOwner;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AccountStatus status;

    @Version
    private long version;

    public Account() {

    }

    public Account(UserEntity accountOwner) {
        this.accountOwner = accountOwner;
        this.balance = new BigDecimal("0");
        this.status =  AccountStatus.ACTIVE;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public UserEntity getAccountOwner() {
        return accountOwner;
    }

    public void setAccountOwner(UserEntity accountOwner) {
        this.accountOwner = accountOwner;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public void deposit(BigDecimal amount) {
        if(status == AccountStatus.SUSPENDED || status == AccountStatus.CLOSED) {
            throw new ResourceStateException("Account is " + status + " and cannot receive funds");
        }
        requirePositive(amount);

        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if(status != AccountStatus.ACTIVE) {
            throw new ResourceStateException("Account is " +  status + " and cannot be withdrawn from");
        }

        requirePositive(amount);

        if(balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException();
        }

        balance = balance.subtract(amount);
    }

    private static void requirePositive(BigDecimal amount) {
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public void assertActive(){
        if(status == AccountStatus.SUSPENDED) {
            throw new ResourceStateException("Account suspended, please contact an administrator");
        }

        if(status == AccountStatus.FROZEN) {
            throw new ResourceStateException("Account is frozen, please reactivate before transacting");
        }
    }

    public void assertNotSuspended(){
        if(status == AccountStatus.SUSPENDED) {
            throw new ResourceStateException("Account suspended, please contact an administrator");
        }
    }

    public void assertNotClosed() {
        if(status != AccountStatus.CLOSED) {
            throw new ResourceStateException("Account is closed and cannot be transacted with");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Account account)) return false;
        return Objects.equals(id, account.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
