package net.elhassani.credit;

import net.elhassani.credit.domaine.Canal;
import net.elhassani.credit.domaine.CreditService;
import net.elhassani.credit.evenements.EnvoiEvenement;
import net.elhassani.credit.telegram.LiaisonService;
import net.elhassani.credit.telegram.OutilsMcp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:telegram",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class TelegramTest {

    @Autowired OutilsMcp outils;
    @Autowired LiaisonService liaison;
    @Autowired CreditService credits;
    @Autowired MockMvc mvc;
    @MockitoBean EnvoiEvenement envoi;

    @Test
    void unCompteLieDeposeAuNomDuClient() {
        String code = liaison.genererCode("client-t1").getCode();
        assertThat(outils.lierCompte(code, 101).succes()).isTrue();
        assertThat(outils.deposerDemande(101, new BigDecimal("20000"), 12).succes()).isTrue();
        assertThat(credits.duClient("client-t1")).singleElement()
                .satisfies(d -> assertThat(d.getCanal()).isEqualTo(Canal.TELEGRAM));
    }

    @Test
    void unCodeNeSertQuUneFois() {
        String code = liaison.genererCode("client-t2").getCode();
        assertThat(outils.lierCompte(code, 102).succes()).isTrue();
        assertThat(outils.lierCompte(code, 103).succes()).isFalse();
    }

    @Test
    void unCompteNonLieNePeutRienDeposer() {
        assertThat(outils.deposerDemande(999, new BigDecimal("20000"), 12).succes()).isFalse();
    }

    @Test
    void lesReglesSontLesMemesQuePourAngular() {
        outils.lierCompte(liaison.genererCode("client-t3").getCode(), 104);
        assertThat(outils.deposerDemande(104, new BigDecimal("5"), 12).succes()).isFalse();
        assertThat(credits.duClient("client-t3")).isEmpty();
    }

    @Test
    void unClientNePeutPasAppelerMcp() throws Exception {
        mvc.perform(post("/mcp").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENT")))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }
}
