package net.elhassani.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test",
        "spring.kafka.listener.auto-startup=false",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class NotificationTest {

    private static final String DECISION = """
            {"eventId": "evt-1", "type": "DECISION", "reference": "DC-1", "clientId": "client-a",
             "canal": "ANGULAR", "statut": "ACCEPTEE", "motif": "Dossier complet"}""";

    @Autowired MockMvc mvc;
    @Autowired EcouteurDecisions ecouteur;
    @Autowired NotificationRepository notifications;

    @BeforeEach
    void vider() {
        notifications.deleteAll();
    }

    private static RequestPostProcessor utilisateur(String id, String role) {
        return jwt().jwt(j -> j.subject(id)).authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void leMemeEvenementRecuDeuxFoisCreeUneSeuleNotification() throws Exception {
        ecouteur.recevoir(DECISION);
        ecouteur.recevoir(DECISION);
        mvc.perform(get("/api/notifications").with(utilisateur("client-a", "CLIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].reference").value("DC-1"));
    }

    @Test
    void unClientNeVoitPasLesNotificationsDunAutre() throws Exception {
        ecouteur.recevoir(DECISION);
        mvc.perform(get("/api/notifications").with(utilisateur("client-b", "CLIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unConseillerNAPasAccesAuxNotificationsClient() throws Exception {
        mvc.perform(get("/api/notifications").with(utilisateur("conseiller", "CONSEILLER")))
                .andExpect(status().isForbidden());
    }
}
