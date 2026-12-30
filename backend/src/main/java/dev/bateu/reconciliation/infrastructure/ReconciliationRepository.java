package dev.bateu.reconciliation.infrastructure;

import dev.bateu.reconciliation.domain.Reconciliation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReconciliationRepository extends JpaRepository<Reconciliation, Long> {
}
