package net.elhassani.notification;

/** Seuls les champs utiles de l'événement sont lus ; les autres sont ignorés. */
public record DecisionRecue(String eventId, String reference, String clientId, String statut, String motif) { }
