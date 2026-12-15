package com.cfkiatong.springbootbankingapp.entity;

import com.cfkiatong.springbootbankingapp.dto.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transactions_source_account", columnList = "source_account"),
        @Index(name = "idx_transactions_target_account", columnList = "target_account")})
public class Transaction {

    private LocalDateTime timestamp;
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID transactionId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TransactionType type;
    @Column(nullable = false, updatable = false)
    private UUID sourceAccount;
    @Column(updatable = false)
    private UUID targetAccount;
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal transactionAmount;
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal sourceBalanceBefore;
    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal sourceBalanceAfter;
    @Column(updatable = false)
    private BigDecimal targetBalanceBefore;
    @Column(updatable = false)
    private BigDecimal targetBalanceAfter;

    protected Transaction() {

    }

    public Transaction(LocalDateTime timestamp,
                       TransactionType type,
                       UUID sourceAccount,
                       UUID targetAccount,
                       BigDecimal transactionAmount,
                       BigDecimal sourceBalanceBefore,
                       BigDecimal sourceBalanceAfter,
                       BigDecimal targetBalanceBefore,
                       BigDecimal targetBalanceAfter) {

        this.timestamp = timestamp;
        this.type = type;
        this.sourceAccount = sourceAccount;
        this.targetAccount = targetAccount;
        this.transactionAmount = transactionAmount;
        this.sourceBalanceBefore = sourceBalanceBefore;
        this.sourceBalanceAfter = sourceBalanceAfter;
        this.targetBalanceBefore = targetBalanceBefore;
        this.targetBalanceAfter = targetBalanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(UUID transactionId) {
        this.transactionId = transactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public UUID getSourceAccount() {
        return sourceAccount;
    }

    public UUID getTargetAccount() {
        return targetAccount;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public BigDecimal getSourceBalanceBefore() {
        return sourceBalanceBefore;
    }

    public BigDecimal getSourceBalanceAfter() {
        return sourceBalanceAfter;
    }

    public BigDecimal getTargetBalanceBefore() {
        return targetBalanceBefore;
    }

    public BigDecimal getTargetBalanceAfter() {
        return targetBalanceAfter;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(transactionId);
    }
}