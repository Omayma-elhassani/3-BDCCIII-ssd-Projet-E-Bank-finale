package net.elhassani.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EcouteurDecisions {

    private static final Logger log = LoggerFactory.getLogger(EcouteurDecisions.class);

    private final NotificationRepository notifications;
    private final ObjectMapper json;

    public EcouteurDecisions(NotificationRepository notifications, ObjectMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "credit.decisions")
    public void recevoir(String contenu) throws JsonProcessingException {
        var decision = json.readValue(contenu, DecisionRecue.class);
        if (notifications.existsByEventId(decision.eventId())) {
            log.info("Événement {} déjà traité", decision.eventId());
            return;
        }
        String resultat = "ACCEPTEE".equals(decision.statut()) ? "acceptée" : "refusée";
        String message = "Votre demande %s a été %s. Motif : %s"
                .formatted(decision.reference(), resultat, decision.motif());
        try {
            notifications.save(new Notification(decision.eventId(), decision.clientId(),
                    decision.reference(), message, Instant.now()));
        } catch (DataIntegrityViolationException e) {
            // Deux livraisons simultanées : la base n'a gardé que la première.
            if (!notifications.existsByEventId(decision.eventId())) throw e;
        }
    }
}
