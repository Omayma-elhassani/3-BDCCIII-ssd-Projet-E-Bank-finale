package net.elhassani.credit.telegram;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class CodeLiaison {

    /** Un seul code actif par client. */
    @Id
    private String clientId;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private Instant expiration;

    protected CodeLiaison() { }

    public CodeLiaison(String clientId, String code, Instant expiration) {
        this.clientId = clientId;
        this.code = code;
        this.expiration = expiration;
    }

    public String getClientId() { return clientId; }
    public String getCode() { return code; }
    public Instant getExpiration() { return expiration; }
}
