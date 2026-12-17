package dev.bateu.importing.infrastructure;

import dev.bateu.importing.domain.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankTransactionRepository extends JpaRepository <BankTransaction,Long> {

}
