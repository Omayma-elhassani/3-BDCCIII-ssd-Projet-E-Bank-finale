package net.elhassani.credit.telegram;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
@Transactional
public class LiaisonService {

    /** Sans 0, O, 1 ni I, faciles à confondre. */
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final Duration VALIDITE = Duration.ofMinutes(10);

    private final SecureRandom hasard = new SecureRandom();
    private final CodeLiaisonRepository codes;
    private final LienTelegramRepository liens;

    public LiaisonService(CodeLiaisonRepository codes, LienTelegramRepository liens) {
        this.codes = codes;
        this.liens = liens;
    }

    /** Appelé depuis Angular : l'identité du client est déjà vérifiée par Keycloak. */
    public CodeLiaison genererCode(String clientId) {
        var code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            code.append(ALPHABET.charAt(hasard.nextInt(ALPHABET.length())));
        }
        return codes.save(new CodeLiaison(clientId, code.toString(), Instant.now().plus(VALIDITE)));
    }

    /** Appelé par le bot. Le code ne sert qu'une fois. */
    public boolean lier(String code, long telegramId) {
        var trouve = codes.findByCode(code.trim().toUpperCase());
        if (trouve.isEmpty()) return false;
        codes.delete(trouve.get());
        if (trouve.get().getExpiration().isBefore(Instant.now())) return false;

        // Un nouveau lien remplace l'ancien, côté client comme côté Telegram.
        String clientId = trouve.get().getClientId();
        liens.findByClientId(clientId).ifPresent(liens::delete);
        liens.deleteById(telegramId);
        liens.flush();
        liens.save(new LienTelegram(telegramId, clientId));
        return true;
    }

    @Transactional(readOnly = true)
    public Optional<String> clientDe(long telegramId) {
        return liens.findById(telegramId).map(LienTelegram::getClientId);
    }

    @Transactional(readOnly = true)
    public boolean estLie(String clientId) {
        return liens.findByClientId(clientId).isPresent();
    }
}
