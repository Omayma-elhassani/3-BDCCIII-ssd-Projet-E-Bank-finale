package net.elhassani.customer;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fiches fictives : les identifiants sont ceux du realm Keycloak importé. */
@Component
public class DonneesDemo implements CommandLineRunner {

    private final ClientRepository clients;

    public DonneesDemo(ClientRepository clients) {
        this.clients = clients;
    }

    @Override
    public void run(String... args) {
        if (clients.count() > 0) return;
        clients.saveAll(List.of(
                new Client("11111111-1111-4111-8111-111111111111", "Client Un Demo", "client1@ebank.test", "Casablanca"),
                new Client("22222222-2222-4222-8222-222222222222", "Client Deux Demo", "client2@ebank.test", "Rabat")));
    }
}
