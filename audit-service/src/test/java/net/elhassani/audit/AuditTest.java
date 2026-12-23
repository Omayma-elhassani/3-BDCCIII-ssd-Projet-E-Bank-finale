package net.elhassani.audit;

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
class AuditTest {

    private static final String DEPOT = """
            {"eventId": "evt-1", "type": "DEPOT", "reference": "DC-1", "clientId": "client-a", "canal": "TELEGRAM",
             "montant": 20000, "dureeMois": 12, "statut": "EN_ATTENTE", "date": "2026-12-23T10:00:00Z"}""";
    private static final String DECISION = """
            {"eventId": "evt-2", "type": "DECISION", "reference": "DC-1", "clientId": "client-a", "canal": "TELEGRAM",
             "montant": 20000, "dureeMois": 12, "statut": "ACCEPTEE", "motif": "Ok", "date": "2026-12-23T11:00:00Z"}""";

    @Autowired MockMvc mvc;
    @Autowired EcouteurCredit ecouteur;
    @Autowired AuditRepository audit;

    @BeforeEach
    void vider() {
        audit.deleteAll();
    }

    private static RequestPostProcessor utilisateur(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void lHistoriqueEstOrdonneEtSansDoublon() throws Exception {
        ecouteur.recevoir(DECISION);
        ecouteur.recevoir(DEPOT);
        ecouteur.recevoir(DEPOT);
        mvc.perform(get("/api/audit/DC-1").with(utilisateur("CONSEILLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("DEPOT"));
    }

    @Test
    void unClientNAPasAccesALAudit() throws Exception {
        mvc.perform(get("/api/audit/DC-1").with(utilisateur("CLIENT"))).andExpect(status().isForbidden());
    }
}
