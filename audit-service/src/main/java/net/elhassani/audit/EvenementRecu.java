package net.elhassani.audit;

import java.math.BigDecimal;
import java.time.Instant;

public record EvenementRecu(String eventId, String type, String reference, String canal, BigDecimal montant,
                            int dureeMois, String statut, String motif, Instant date) { }
