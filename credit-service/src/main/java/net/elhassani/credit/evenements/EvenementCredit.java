package net.elhassani.credit.evenements;

import net.elhassani.credit.domaine.DemandeCredit;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** eventId permet aux consommateurs de reconnaître un événement déjà traité. */
public record EvenementCredit(String eventId, Type type, String reference, String clientId, String canal,
                              BigDecimal montant, int dureeMois, String statut, String motif, Instant date) {

    public enum Type { DEPOT, DECISION }

    public static EvenementCredit depot(DemandeCredit d) {
        return creer(Type.DEPOT, d, d.getDateDepot());
    }

    public static EvenementCredit decision(DemandeCredit d) {
        return creer(Type.DECISION, d, d.getDateDecision());
    }

    private static EvenementCredit creer(Type type, DemandeCredit d, Instant date) {
        return new EvenementCredit(UUID.randomUUID().toString(), type, d.getReference(), d.getClientId(),
                d.getCanal().name(), d.getMontant(), d.getDureeMois(), d.getStatut().name(), d.getMotif(), date);
    }
}
