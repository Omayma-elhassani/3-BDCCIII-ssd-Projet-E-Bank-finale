package net.elhassani.audit;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class EntreeAudit {

    @Id
    private String eventId;

    @Column(nullable = false)
    private String reference;
    private String type;
    private String canal;
    private BigDecimal montant;
    private int dureeMois;
    private String statut;
    private String motif;
    @Column(name = "date_evenement")
    private Instant date;

    protected EntreeAudit() { }

    public EntreeAudit(EvenementRecu e) {
        this.eventId = e.eventId();
        this.reference = e.reference();
        this.type = e.type();
        this.canal = e.canal();
        this.montant = e.montant();
        this.dureeMois = e.dureeMois();
        this.statut = e.statut();
        this.motif = e.motif();
        this.date = e.date();
    }

    public String getEventId() { return eventId; }
    public String getReference() { return reference; }
    public String getType() { return type; }
    public String getCanal() { return canal; }
    public BigDecimal getMontant() { return montant; }
    public int getDureeMois() { return dureeMois; }
    public String getStatut() { return statut; }
    public String getMotif() { return motif; }
    public Instant getDate() { return date; }
}
