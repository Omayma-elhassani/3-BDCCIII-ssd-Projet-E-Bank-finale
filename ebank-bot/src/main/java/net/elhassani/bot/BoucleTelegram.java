package net.elhassani.bot;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Lit les messages par « long polling » : aucune adresse publique n'est nécessaire. */
@Component
@ConditionalOnProperty(name = "bot.actif", havingValue = "true", matchIfMissing = true)
public class BoucleTelegram implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BoucleTelegram.class);

    private final String token;
    private final Conversation conversation;
    private final RestClient http = RestClient.create();

    public BoucleTelegram(@Value("${telegram.token}") String token, ServiceCredit service) {
        this.token = token;
        this.conversation = new Conversation(service);
    }

    @Override
    public void run(String... args) throws InterruptedException {
        if (token.isBlank()) {
            log.error("Token Telegram absent : créez ebank-bot/secrets.properties (voir secrets.properties.example).");
            return;
        }
        log.info("Bot démarré.");
        long prochain = 0;
        while (true) {
            try {
                var reponse = http.get()
                        .uri("https://api.telegram.org/bot{token}/getUpdates?timeout=30&offset={offset}", token, prochain)
                        .retrieve().body(JsonNode.class);
                for (JsonNode evenement : reponse.path("result")) {
                    prochain = evenement.path("update_id").asLong() + 1;
                    traiter(evenement.path("message"));
                }
            } catch (RuntimeException e) {
                // Le message d'erreur peut contenir l'URL, donc le token : on ne l'écrit pas.
                log.warn("Telegram injoignable ({}), nouvel essai dans 5 secondes.", e.getClass().getSimpleName());
                Thread.sleep(5000);
            }
        }
    }

    private void traiter(JsonNode message) {
        // Conversations privées uniquement : les données du client ne partent jamais dans un groupe.
        if (!"private".equals(message.path("chat").path("type").asText()) || !message.has("text")) return;
        // L'identifiant vient de Telegram, pas du texte écrit par l'utilisateur.
        long telegramId = message.path("from").path("id").asLong();
        String reponse = conversation.repondre(telegramId, message.path("text").asText());
        http.post().uri("https://api.telegram.org/bot{token}/sendMessage", token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("chat_id", message.path("chat").path("id").asLong(), "text", reponse))
                .retrieve().toBodilessEntity();
    }
}
