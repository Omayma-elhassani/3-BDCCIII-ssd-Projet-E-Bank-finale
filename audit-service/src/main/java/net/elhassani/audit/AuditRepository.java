package net.elhassani.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<EntreeAudit, String> {
    List<EntreeAudit> findByReferenceOrderByDate(String reference);
}
