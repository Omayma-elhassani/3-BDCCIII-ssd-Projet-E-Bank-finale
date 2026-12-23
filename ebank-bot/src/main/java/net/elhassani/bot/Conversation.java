package net.elhassani.bot;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Dialogue guidé. Rien n'est transmis au service de crédit avant un « oui » explicite :
 * un échange interrompu ne crée donc aucune demande.
 */
public class Conversation {

    private enum Etape { MONTANT, DUREE, CONFIRMATION }

    private static final class Brouillon {
        Etape etape = Etape.MONTANT;
        BigDecimal montant;
        int dureeMois;
    }

    private static final String AIDE = """
            Bienvenue chez E-Bank.
            /lier CODE : lier votre compte
            /credit : demander un crédit
            /demandes : suivre vos demandes
            /annuler : abandonner la saisie""";

    private final Map<Long, Brouillon> brouillons = new HashMap<>();
    private final ServiceCredit service;

    public Conversation(ServiceCredit service) {
        this.service = service;
    }

    public String repondre(long telegramId, String texte) {
        String message = texte.trim();
        String[] mots = message.split("\\s+", 2);
        try {
            switch (mots[0].toLowerCase(Locale.ROOT)) {
                case "/start", "/aide" -> { return AIDE; }
                case "/lier" -> {
                    return mots.length < 2 ? "Envoyez /lier suivi du code affiché dans votre espace E-Bank."
                            : service.lier(mots[1], telegramId).message();
                }
                case "/demandes" -> { return service.suivre(telegramId).message(); }
                case "/annuler" -> {
                    return brouillons.remove(telegramId) == null ? "Aucune saisie en cours."
                            : "Saisie abandonnée. Aucune demande n'a été créée.";
                }
                case "/credit" -> {
                    brouillons.put(telegramId, new Brouillon());
                    return "Quel montant souhaitez-vous, en MAD ?";
                }
                default -> { return poursuivre(telegramId, message); }
            }
        } catch (ServiceIndisponibleException e) {
            return "Le service de crédit est indisponible. Réessayez dans quelques minutes.";
        }
    }

    private String poursuivre(long telegramId, String message) {
        var brouillon = brouillons.get(telegramId);
        if (brouillon == null) return AIDE;
        return switch (brouillon.etape) {
            case MONTANT -> lireMontant(brouillon, message);
            case DUREE -> lireDuree(brouillon, message);
            case CONFIRMATION -> confirmer(telegramId, brouillon, message);
        };
    }

    private String lireMontant(Brouillon brouillon, String message) {
        String nombre = message.replaceAll("[\\s\\u00A0\\u202F]", "").replace(',', '.');
        if (!nombre.matches("\\d{1,7}(\\.\\d{1,2})?")) {
            return "Montant non reconnu. Exemple : 50000";
        }
        brouillon.montant = new BigDecimal(nombre);
        brouillon.etape = Etape.DUREE;
        return "Sur combien de mois ?";
    }

    private String lireDuree(Brouillon brouillon, String message) {
        if (!message.matches("\\d{1,3}")) {
            return "Durée non reconnue. Exemple : 24";
        }
        brouillon.dureeMois = Integer.parseInt(message);
        brouillon.etape = Etape.CONFIRMATION;
        return "Récapitulatif : " + brouillon.montant.toPlainString() + " MAD sur " + brouillon.dureeMois
                + " mois.\nRépondez « oui » pour confirmer ou « non » pour abandonner.";
    }

    private String confirmer(long telegramId, Brouillon brouillon, String message) {
        switch (message.toLowerCase(Locale.ROOT)) {
            case "oui" -> {
                // Retiré avant l'appel : un deuxième « oui » ne peut pas créer une deuxième demande.
                brouillons.remove(telegramId);
                try {
                    return service.deposer(telegramId, brouillon.montant, brouillon.dureeMois).message();
                } catch (ServiceIndisponibleException e) {
                    return "Le service de crédit n'a pas répondu. Vérifiez avec /demandes avant de recommencer.";
                }
            }
            case "non" -> {
                brouillons.remove(telegramId);
                return "Saisie abandonnée. Aucune demande n'a été créée.";
            }
            default -> { return "Répondez « oui » pour confirmer ou « non » pour abandonner."; }
        }
    }
}
