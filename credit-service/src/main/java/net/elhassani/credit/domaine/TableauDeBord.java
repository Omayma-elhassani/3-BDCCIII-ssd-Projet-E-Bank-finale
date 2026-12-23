package net.elhassani.credit.domaine;

import java.time.Duration;
import java.util.List;

/** delaiMoyenMinutes vaut null tant qu'aucune demande n'est traitée. */
public record TableauDeBord(long enAttente, long acceptees, long refusees, Double delaiMoyenMinutes) {

    public static TableauDeBord calculer(List<DemandeCredit> demandes) {
        var delai = demandes.stream()
                .filter(d -> d.getDateDecision() != null)
                .mapToLong(d -> Duration.between(d.getDateDepot(), d.getDateDecision()).toSeconds())
                .average();
        return new TableauDeBord(
                compter(demandes, StatutDemande.EN_ATTENTE),
                compter(demandes, StatutDemande.ACCEPTEE),
                compter(demandes, StatutDemande.REFUSEE),
                delai.isPresent() ? delai.getAsDouble() / 60 : null);
    }

    private static long compter(List<DemandeCredit> demandes, StatutDemande statut) {
        return demandes.stream().filter(d -> d.getStatut() == statut).count();
    }
}
