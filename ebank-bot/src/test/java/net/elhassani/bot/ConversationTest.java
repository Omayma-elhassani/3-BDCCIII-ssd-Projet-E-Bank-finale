package net.elhassani.bot;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationTest {

    private final List<String> depots = new ArrayList<>();

    private final Conversation conversation = new Conversation(new ServiceCredit() {
        public Reponse lier(String code, long id) { return new Reponse(true, "lié " + code); }
        public Reponse deposer(long id, BigDecimal montant, int duree) {
            depots.add(id + ":" + montant + ":" + duree);
            return new Reponse(true, "Référence : DC-1");
        }
        public Reponse suivre(long id) { return new Reponse(true, "liste"); }
    });

    private String dire(String... messages) {
        String reponse = null;
        for (String m : messages) reponse = conversation.repondre(1, m);
        return reponse;
    }

    @Test
    void ouiDeposeUneSeuleFois() {
        assertThat(dire("/credit", "50 000", "24", "oui")).contains("DC-1");
        dire("oui");
        assertThat(depots).containsExactly("1:50000:24");
    }

    @Test
    void unEchangeInterrompuNeCreeRien() {
        dire("/credit", "50000", "24");
        assertThat(dire("peut-être")).contains("oui");
        dire("/annuler");
        dire("oui");
        assertThat(depots).isEmpty();
    }

    @Test
    void uneSaisieInvalideEstRedemandee() {
        assertThat(dire("/credit", "beaucoup")).contains("Montant non reconnu");
        assertThat(dire("50000", "deux ans")).contains("Durée non reconnue");
    }
}
