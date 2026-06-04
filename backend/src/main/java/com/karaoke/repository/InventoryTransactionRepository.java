package com.karaoke.repository;

import com.karaoke.entity.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    Page<InventoryTransaction> findByMenuItemId(Long menuItemId, Pageable pageable);

    Page<InventoryTransaction> findByType(InventoryTransaction.TransactionType type, Pageable pageable);
}
