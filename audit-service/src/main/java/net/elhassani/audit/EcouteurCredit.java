package net.elhassani.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Groupe Kafka distinct des notifications : l'audit reçoit donc tous les événements. */
@Component
public class EcouteurCredit {

    private final AuditRepository audit;
    private final ObjectMapper json;

    public EcouteurCredit(AuditRepository audit, ObjectMapper json) {
        this.audit = audit;
        this.json = json;
    }

    @KafkaListener(topics = {"credit.depots", "credit.decisions"})
    public void recevoir(String contenu) throws JsonProcessingException {
        var evenement = json.readValue(contenu, EvenementRecu.class);
        // eventId est la clé primaire : un événement rejoué ne crée pas de deuxième ligne.
        if (!audit.existsById(evenement.eventId())) {
            audit.save(new EntreeAudit(evenement));
        }
    }
}
