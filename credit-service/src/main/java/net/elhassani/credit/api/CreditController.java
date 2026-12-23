package net.elhassani.credit.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import net.elhassani.credit.domaine.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/credits")
public class CreditController {

    public record Depot(@NotNull @DecimalMin("1000") @DecimalMax("1000000") @Digits(integer = 7, fraction = 2)
                        BigDecimal montant,
                        @NotNull @Min(6) @Max(300) Integer dureeMois) { }

    public record Decision(@NotNull Boolean acceptee, @NotBlank @Size(max = 255) String motif) { }

    public record DemandeVue(String reference, String clientId, BigDecimal montant, int dureeMois, Canal canal,
                             StatutDemande statut, Instant dateDepot, Instant dateDecision, String motif) {
        static DemandeVue de(DemandeCredit d) {
            return new DemandeVue(d.getReference(), d.getClientId(), d.getMontant(), d.getDureeMois(), d.getCanal(),
                    d.getStatut(), d.getDateDepot(), d.getDateDecision(), d.getMotif());
        }
    }

    private final CreditService service;

    public CreditController(CreditService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeVue deposer(@Valid @RequestBody Depot depot, @AuthenticationPrincipal Jwt jwt) {
        // L'identité vient du jeton vérifié, jamais du corps de la requête.
        return DemandeVue.de(service.deposer(jwt.getSubject(), depot.montant(), depot.dureeMois(), Canal.ANGULAR));
    }

    @GetMapping("/mes-demandes")
    public List<DemandeVue> mesDemandes(@AuthenticationPrincipal Jwt jwt) {
        return service.duClient(jwt.getSubject()).stream().map(DemandeVue::de).toList();
    }

    @GetMapping("/{reference}")
    public DemandeVue consulter(@PathVariable String reference, Authentication utilisateur) {
        var demande = service.trouver(reference);
        boolean conseiller = utilisateur.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CONSEILLER"));
        if (!conseiller && !demande.getClientId().equals(utilisateur.getName())) {
            throw new AccessDeniedException("Cette demande appartient à un autre client.");
        }
        return DemandeVue.de(demande);
    }

    @GetMapping
    public List<DemandeVue> toutes(@RequestParam(required = false) StatutDemande statut) {
        return service.toutes(statut).stream().map(DemandeVue::de).toList();
    }

    @PostMapping("/{reference}/decision")
    public DemandeVue decider(@PathVariable String reference, @Valid @RequestBody Decision decision) {
        return DemandeVue.de(service.decider(reference, decision.acceptee(), decision.motif()));
    }

    @GetMapping("/tableau-de-bord")
    public TableauDeBord tableauDeBord(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        return service.tableauDeBord(du, au);
    }
}
