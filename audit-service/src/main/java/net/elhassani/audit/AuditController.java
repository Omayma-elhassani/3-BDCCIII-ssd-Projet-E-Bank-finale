package net.elhassani.audit;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AuditController {

    private final AuditRepository audit;

    public AuditController(AuditRepository audit) {
        this.audit = audit;
    }

    @GetMapping("/api/audit/{reference}")
    public List<EntreeAudit> historique(@PathVariable String reference) {
        return audit.findByReferenceOrderByDate(reference);
    }
}
