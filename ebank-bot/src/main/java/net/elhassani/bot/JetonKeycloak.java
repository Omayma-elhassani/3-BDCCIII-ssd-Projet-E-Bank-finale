package net.elhassani.bot;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;

/** Jeton du compte de service du bot, renouvelé 30 secondes avant son expiration. */
@Component
public class JetonKeycloak {

    record Jeton(@JsonProperty("access_token") String valeur, @JsonProperty("expires_in") long secondes) { }

    private final RestClient http = RestClient.create();
    private final String url;
    private final String clientId;
    private final String secret;
    private String valeur;
    private Instant expiration = Instant.EPOCH;

    public JetonKeycloak(@Value("${keycloak.token-url}") String url,
                         @Value("${keycloak.client-id}") String clientId,
                         @Value("${keycloak.client-secret}") String secret) {
        this.url = url;
        this.clientId = clientId;
        this.secret = secret;
    }

    public synchronized String valeur() {
        if (Instant.now().isAfter(expiration.minusSeconds(30))) {
            var formulaire = new LinkedMultiValueMap<String, String>();
            formulaire.add("grant_type", "client_credentials");
            formulaire.add("client_id", clientId);
            formulaire.add("client_secret", secret);
            var jeton = http.post().uri(url).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formulaire).retrieve().body(Jeton.class);
            valeur = jeton.valeur();
            expiration = Instant.now().plusSeconds(jeton.secondes());
        }
        return valeur;
    }
}
