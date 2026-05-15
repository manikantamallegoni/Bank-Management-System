package net.javaguides.repository;

import net.javaguides.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Correct method based on your entity
    List<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId);

}