package net.elhassani.credit.telegram;

import net.elhassani.credit.domaine.Canal;
import net.elhassani.credit.domaine.CreditService;
import net.elhassani.credit.domaine.DemandeInvalideException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

/** Outils exposés sur /mcp, réservés au rôle BOT. Aucun ne permet de prendre une décision. */
@Component
public class OutilsMcp {

    public record Reponse(boolean succes, String message) { }

    private static final Reponse NON_LIE = new Reponse(false,
            "Votre compte Telegram n'est pas lié. Générez un code dans votre espace E-Bank, puis envoyez /lier CODE.");

    private final CreditService credits;
    private final LiaisonService liaison;

    public OutilsMcp(CreditService credits, LiaisonService liaison) {
        this.credits = credits;
        this.liaison = liaison;
    }

    @Tool(name = "lier_compte", description = "Associe un compte Telegram au client qui a généré le code")
    public Reponse lierCompte(@ToolParam(description = "Code affiché dans Angular") String code,
                              @ToolParam(description = "Identifiant Telegram de l'expéditeur") long telegramId) {
        return liaison.lier(code, telegramId)
                ? new Reponse(true, "Votre compte Telegram est lié à E-Bank.")
                : new Reponse(false, "Code invalide ou expiré. Générez-en un nouveau dans votre espace E-Bank.");
    }

    @Tool(name = "deposer_demande", description = "Enregistre une demande de crédit déjà confirmée par le client")
    public Reponse deposerDemande(@ToolParam(description = "Identifiant Telegram de l'expéditeur") long telegramId,
                                  @ToolParam(description = "Montant en MAD") BigDecimal montant,
                                  @ToolParam(description = "Durée en mois") int dureeMois) {
        var client = liaison.clientDe(telegramId);
        if (client.isEmpty()) return NON_LIE;
        try {
            var demande = credits.deposer(client.get(), montant, dureeMois, Canal.TELEGRAM);
            return new Reponse(true, "Demande enregistrée. Référence : " + demande.getReference());
        } catch (DemandeInvalideException e) {
            return new Reponse(false, e.getMessage());
        }
    }

    @Tool(name = "suivre_demandes", description = "Liste les demandes du client lié à ce compte Telegram")
    public Reponse suivreDemandes(@ToolParam(description = "Identifiant Telegram de l'expéditeur") long telegramId) {
        var client = liaison.clientDe(telegramId);
        if (client.isEmpty()) return NON_LIE;
        String liste = credits.duClient(client.get()).stream().limit(10)
                .map(d -> d.getReference() + " : " + d.getMontant().toPlainString() + " MAD sur " + d.getDureeMois()
                        + " mois, " + switch (d.getStatut()) {
                            case EN_ATTENTE -> "en attente";
                            case ACCEPTEE -> "acceptée (" + d.getMotif() + ")";
                            case REFUSEE -> "refusée (" + d.getMotif() + ")";
                        })
                .collect(Collectors.joining("\n"));
        return new Reponse(true, liste.isEmpty() ? "Vous n'avez aucune demande." : liste);
    }
}
