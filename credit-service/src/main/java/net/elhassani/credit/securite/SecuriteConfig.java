package net.elhassani.credit.securite;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class SecuriteConfig {

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        return http
                // Pas de cookie de session : l'API n'accepte que des jetons Bearer.
                .csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        // Réponses asynchrones et page d'erreur d'une requête déjà contrôlée.
                        .dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/mcp").hasRole("BOT")
                        .requestMatchers("/api/telegram/**").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.POST, "/api/credits").hasRole("CLIENT")
                        .requestMatchers("/api/credits/mes-demandes").hasRole("CLIENT")
                        .requestMatchers(HttpMethod.GET, "/api/credits").hasRole("CONSEILLER")
                        .requestMatchers("/api/credits/tableau-de-bord").hasRole("CONSEILLER")
                        .requestMatchers("/api/credits/*/decision").hasRole("CONSEILLER")
                        .requestMatchers(HttpMethod.GET, "/api/credits/*").hasAnyRole("CLIENT", "CONSEILLER")
                        .anyRequest().denyAll())
                .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    JwtAuthenticationConverter convertisseurJwt() {
        var convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(SecuriteConfig::rolesKeycloak);
        return convertisseur;
    }

    /** Keycloak place les rôles du realm dans realm_access.roles. */
    static Collection<GrantedAuthority> rolesKeycloak(Jwt jwt) {
        Map<String, Object> acces = jwt.getClaimAsMap("realm_access");
        if (acces == null || !(acces.get("roles") instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream()
                .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                .toList();
    }
}
