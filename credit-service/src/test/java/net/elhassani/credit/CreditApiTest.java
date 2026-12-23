package net.elhassani.credit;

import com.jayway.jsonpath.JsonPath;
import net.elhassani.credit.evenements.EnvoiEvenement;
import net.elhassani.credit.evenements.EvenementCredit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class CreditApiTest {

    @Autowired MockMvc mvc;
    @MockitoBean EnvoiEvenement envoi;

    private static RequestPostProcessor utilisateur(String id, String role) {
        return jwt().jwt(j -> j.subject(id)).authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private String deposer(String client) throws Exception {
        String corps = mvc.perform(post("/api/credits").with(utilisateur(client, "CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\": 50000, \"dureeMois\": 24}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corps, "$.reference");
    }

    @Test
    void unDepotPublieUnEvenement() throws Exception {
        String reference = deposer("client-a");
        verify(envoi).envoyer(argThat(e -> e.type() == EvenementCredit.Type.DEPOT
                && e.reference().equals(reference)));
    }

    @Test
    void unMontantInvalideEstRefuse() throws Exception {
        mvc.perform(post("/api/credits").with(utilisateur("client-a", "CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"montant\": -5, \"dureeMois\": 24}"))
                .andExpect(status().isBadRequest());
        verify(envoi, never()).envoyer(any());
    }

    @Test
    void unAutreClientNePeutPasConsulterLaDemande() throws Exception {
        String reference = deposer("client-a");
        mvc.perform(get("/api/credits/" + reference).with(utilisateur("client-a", "CLIENT")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/credits/" + reference).with(utilisateur("client-b", "CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void unClientNePeutNiDeciderNiVoirLeTableauDeBord() throws Exception {
        String reference = deposer("client-a");
        mvc.perform(post("/api/credits/" + reference + "/decision").with(utilisateur("client-a", "CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acceptee\": true, \"motif\": \"moi\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/credits/tableau-de-bord").with(utilisateur("client-a", "CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void uneDecisionEstDefinitive() throws Exception {
        String url = "/api/credits/" + deposer("client-a") + "/decision";
        mvc.perform(post(url).with(utilisateur("conseiller", "CONSEILLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acceptee\": false, \"motif\": \"Revenus insuffisants\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REFUSEE"));
        mvc.perform(post(url).with(utilisateur("conseiller", "CONSEILLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"acceptee\": true, \"motif\": \"Finalement oui\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void sansJetonLAccesEstRefuse() throws Exception {
        mvc.perform(get("/api/credits/mes-demandes")).andExpect(status().isUnauthorized());
    }
}
