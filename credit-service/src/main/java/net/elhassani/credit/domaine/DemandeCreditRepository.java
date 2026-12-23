package net.elhassani.credit.domaine;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DemandeCreditRepository extends JpaRepository<DemandeCredit, Long> {
    Optional<DemandeCredit> findByReference(String reference);
    List<DemandeCredit> findByClientIdOrderByDateDepotDesc(String clientId);
    List<DemandeCredit> findAllByOrderByDateDepotDesc();
    List<DemandeCredit> findByStatutOrderByDateDepotDesc(StatutDemande statut);
    /** Période [debut, fin[ : la borne de fin est exclue. */
    List<DemandeCredit> findByDateDepotGreaterThanEqualAndDateDepotLessThan(Instant debut, Instant fin);
}
