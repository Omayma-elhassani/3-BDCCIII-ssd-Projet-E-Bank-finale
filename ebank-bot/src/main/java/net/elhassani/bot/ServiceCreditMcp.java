package net.elhassani.bot;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

/** Client MCP du service de crédit. */
@Component
public class ServiceCreditMcp implements ServiceCredit {

    private static final Logger log = LoggerFactory.getLogger(ServiceCreditMcp.class);

    private final String url;
    private final JetonKeycloak jeton;
    private final ObjectMapper json;
    private volatile String jetonCourant;
    private McpSyncClient client;

    public ServiceCreditMcp(@Value("${credit.url}") String url, JetonKeycloak jeton, ObjectMapper json) {
        this.url = url;
        this.jeton = jeton;
        this.json = json;
    }

    @Override
    public Reponse lier(String code, long telegramId) {
        return appeler("lier_compte", Map.of("code", code, "telegramId", telegramId));
    }

    @Override
    public Reponse deposer(long telegramId, BigDecimal montant, int dureeMois) {
        return appeler("deposer_demande",
                Map.of("telegramId", telegramId, "montant", montant, "dureeMois", dureeMois));
    }

    @Override
    public Reponse suivre(long telegramId) {
        return appeler("suivre_demandes", Map.of("telegramId", telegramId));
    }

    private synchronized Reponse appeler(String outil, Map<String, Object> arguments) {
        try {
            jetonCourant = jeton.valeur();
            if (client == null) client = connecter();
            var resultat = client.callTool(new McpSchema.CallToolRequest(outil, arguments));
            if (Boolean.TRUE.equals(resultat.isError())) {
                throw new IllegalStateException("Échec de l'outil " + outil);
            }
            var texte = (McpSchema.TextContent) resultat.content().get(0);
            return json.readValue(texte.text(), Reponse.class);
        } catch (Exception e) {
            log.error("Appel MCP {} impossible", outil, e);
            // La session est peut-être perdue (service redémarré) : on se reconnectera au prochain appel.
            if (client != null) client.close();
            client = null;
            throw new ServiceIndisponibleException(e);
        }
    }

    private McpSyncClient connecter() {
        var transport = HttpClientStreamableHttpTransport.builder(url)
                .endpoint("/mcp")
                .httpRequestCustomizer((requete, methode, adresse, corps, contexte) ->
                        requete.setHeader("Authorization", "Bearer " + jetonCourant))
                .build();
        var nouveau = McpClient.sync(transport).requestTimeout(Duration.ofSeconds(15)).build();
        nouveau.initialize();
        return nouveau;
    }
}
