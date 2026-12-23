package net.elhassani.compte;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comptes")
public class CompteController {

    private final CompteRepository comptes;

    public CompteController(CompteRepository comptes) {
        this.comptes = comptes;
    }

    @GetMapping
    public List<Compte> tous() {
        return comptes.findAll();
    }

    @GetMapping("/mes-comptes")
    public List<Compte> mesComptes(@AuthenticationPrincipal Jwt jwt) {
        return comptes.findByClientIdOrderByNumero(jwt.getSubject());
    }
}
