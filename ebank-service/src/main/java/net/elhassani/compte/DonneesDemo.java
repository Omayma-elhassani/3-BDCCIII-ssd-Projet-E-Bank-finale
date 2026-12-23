package net.elhassani.compte;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Comptes fictifs rattachés aux clients du realm Keycloak importé. */
@Component
public class DonneesDemo implements CommandLineRunner {

    private final CompteRepository comptes;

    public DonneesDemo(CompteRepository comptes) {
        this.comptes = comptes;
    }

    @Override
    public void run(String... args) {
        if (comptes.count() > 0) return;
        String client1 = "11111111-1111-4111-8111-111111111111";
        String client2 = "22222222-2222-4222-8222-222222222222";
        comptes.saveAll(List.of(
                new Compte("CPT-1001", client1, Compte.Type.COURANT, new BigDecimal("12500.00")),
                new Compte("CPT-1002", client1, Compte.Type.EPARGNE, new BigDecimal("48000.00")),
                new Compte("CPT-2001", client2, Compte.Type.COURANT, new BigDecimal("7300.50"))));
    }
}
