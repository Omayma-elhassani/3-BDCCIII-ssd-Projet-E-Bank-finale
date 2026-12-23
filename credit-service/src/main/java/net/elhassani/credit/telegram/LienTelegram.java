package net.elhassani.credit.telegram;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Associe un utilisateur Telegram à un client Keycloak. */
@Entity
public class LienTelegram {

    @Id
    private Long telegramId;

    @Column(nullable = false, unique = true)
    private String clientId;

    protected LienTelegram() { }

    public LienTelegram(Long telegramId, String clientId) {
        this.telegramId = telegramId;
        this.clientId = clientId;
    }

    public String getClientId() { return clientId; }
}
