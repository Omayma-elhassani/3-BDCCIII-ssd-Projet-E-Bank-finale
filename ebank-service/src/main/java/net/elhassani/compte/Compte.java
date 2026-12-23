package net.elhassani.compte;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
public class Compte {

    public enum Type { COURANT, EPARGNE }

    @Id
    private String numero;

    @Column(nullable = false)
    private String clientId;

    @Enumerated(EnumType.STRING)
    private Type type;

    @Column(precision = 15, scale = 2)
    private BigDecimal solde;

    protected Compte() { }

    public Compte(String numero, String clientId, Type type, BigDecimal solde) {
        this.numero = numero;
        this.clientId = clientId;
        this.type = type;
        this.solde = solde;
    }

    public String getNumero() { return numero; }
    public String getClientId() { return clientId; }
    public Type getType() { return type; }
    public BigDecimal getSolde() { return solde; }
}
