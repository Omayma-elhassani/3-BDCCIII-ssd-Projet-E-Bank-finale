package net.elhassani.credit.domaine;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class DemandeCredit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String reference;

    /** Identifiant Keycloak (claim "sub") du client propriétaire. */
    @Column(nullable = false, updatable = false)
    private String clientId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    private int dureeMois;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Canal canal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut;

    @Column(nullable = false)
    private Instant dateDepot;

    private Instant dateDecision;
    private String motif;

    /** Verrou optimiste : empêche deux conseillers de décider en même temps. */
    @Version
    private long version;

    protected DemandeCredit() { }

    public DemandeCredit(String reference, String clientId, BigDecimal montant, int dureeMois,
                         Canal canal, Instant dateDepot) {
        this.reference = reference;
        this.clientId = clientId;
        this.montant = montant;
        this.dureeMois = dureeMois;
        this.canal = canal;
        this.dateDepot = dateDepot;
        this.statut = StatutDemande.EN_ATTENTE;
    }

    /** Une demande déjà traitée conserve sa décision. */
    public void decider(boolean acceptee, String motif, Instant date) {
        if (statut != StatutDemande.EN_ATTENTE) {
            throw new DemandeDejaTraiteeException(reference);
        }
        this.statut = acceptee ? StatutDemande.ACCEPTEE : StatutDemande.REFUSEE;
        this.motif = motif;
        this.dateDecision = date;
    }

    public String getReference() { return reference; }
    public String getClientId() { return clientId; }
    public BigDecimal getMontant() { return montant; }
    public int getDureeMois() { return dureeMois; }
    public Canal getCanal() { return canal; }
    public StatutDemande getStatut() { return statut; }
    public Instant getDateDepot() { return dateDepot; }
    public Instant getDateDecision() { return dateDecision; }
    public String getMotif() { return motif; }
}
