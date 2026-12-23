package net.elhassani.credit.domaine;

import net.elhassani.credit.evenements.EvenementCredit;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CreditService {

    private static final ZoneId FUSEAU = ZoneId.of("Africa/Casablanca");

    public static final int MONTANT_MIN = 1_000;
    public static final int MONTANT_MAX = 1_000_000;
    public static final int DUREE_MIN = 6;
    public static final int DUREE_MAX = 300;

    private final DemandeCreditRepository demandes;
    private final ApplicationEventPublisher evenements;

    public CreditService(DemandeCreditRepository demandes, ApplicationEventPublisher evenements) {
        this.demandes = demandes;
        this.evenements = evenements;
    }

    /** Point d'entrée unique des deux canaux. */
    public DemandeCredit deposer(String clientId, BigDecimal montant, int dureeMois, Canal canal) {
        verifier(montant, dureeMois);
        String reference = "DC-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase();
        var demande = demandes.save(
                new DemandeCredit(reference, clientId, montant, dureeMois, canal, Instant.now()));
        evenements.publishEvent(EvenementCredit.depot(demande));
        return demande;
    }

    /** Mêmes règles pour Angular et Telegram. */
    private static void verifier(BigDecimal montant, int dureeMois) {
        if (montant == null || montant.compareTo(BigDecimal.valueOf(MONTANT_MIN)) < 0
                || montant.compareTo(BigDecimal.valueOf(MONTANT_MAX)) > 0
                || montant.stripTrailingZeros().scale() > 2) {
            throw new DemandeInvalideException("Le montant doit être compris entre " + MONTANT_MIN + " et "
                    + MONTANT_MAX + " MAD, avec 2 décimales au plus.");
        }
        if (dureeMois < DUREE_MIN || dureeMois > DUREE_MAX) {
            throw new DemandeInvalideException("La durée doit être comprise entre " + DUREE_MIN + " et "
                    + DUREE_MAX + " mois.");
        }
    }

    public DemandeCredit decider(String reference, boolean acceptee, String motif) {
        var demande = trouver(reference);
        demande.decider(acceptee, motif, Instant.now());
        evenements.publishEvent(EvenementCredit.decision(demande));
        return demande;
    }

    @Transactional(readOnly = true)
    public DemandeCredit trouver(String reference) {
        return demandes.findByReference(reference)
                .orElseThrow(() -> new DemandeIntrouvableException(reference));
    }

    @Transactional(readOnly = true)
    public List<DemandeCredit> duClient(String clientId) {
        return demandes.findByClientIdOrderByDateDepotDesc(clientId);
    }

    @Transactional(readOnly = true)
    public List<DemandeCredit> toutes(StatutDemande statut) {
        return statut == null ? demandes.findAllByOrderByDateDepotDesc()
                : demandes.findByStatutOrderByDateDepotDesc(statut);
    }

    /** Les deux dates sont incluses ; null signifie « sans limite ». */
    @Transactional(readOnly = true)
    public TableauDeBord tableauDeBord(LocalDate du, LocalDate au) {
        Instant debut = du == null ? Instant.EPOCH : du.atStartOfDay(FUSEAU).toInstant();
        Instant fin = au == null ? Instant.now().plusSeconds(1)
                : au.plusDays(1).atStartOfDay(FUSEAU).toInstant();
        return TableauDeBord.calculer(
                demandes.findByDateDepotGreaterThanEqualAndDateDepotLessThan(debut, fin));
    }
}
