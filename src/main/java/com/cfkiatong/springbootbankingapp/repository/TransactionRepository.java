package com.cfkiatong.springbootbankingapp.repository;

import com.cfkiatong.springbootbankingapp.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    List<Transaction> findBySourceAccount(UUID uuid);
    List<Transaction> findByTargetAccount(UUID uuid);

    @Query("""
            select t from Transaction t
            where t.sourceAccount in :accountIds or t.targetAccount in :accountIds
            order by t.timestamp desc, t.transactionId desc
            """)
    Page<Transaction> findByAccountIds(@Param("accountIds") Collection<UUID> accountIds, Pageable pageable);
}
