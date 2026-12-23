package net.elhassani.credit.evenements;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class EnvoiKafka implements EnvoiEvenement {

    private static final Logger log = LoggerFactory.getLogger(EnvoiKafka.class);

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public EnvoiKafka(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @Override
    public void envoyer(EvenementCredit e) {
        String topic = e.type() == EvenementCredit.Type.DEPOT ? "credit.depots" : "credit.decisions";
        try {
            // La clé est la référence : les événements d'une demande gardent leur ordre dans un topic.
            kafka.send(topic, e.reference(), json.writeValueAsString(e)).whenComplete((ok, erreur) -> {
                if (erreur != null) log.error("Événement {} non publié", e.eventId(), erreur);
            });
        } catch (JsonProcessingException | RuntimeException erreur) {
            log.error("Événement {} non publié", e.eventId(), erreur);
        }
    }
}
