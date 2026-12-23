package net.elhassani.credit.domaine;

public class DemandeIntrouvableException extends RuntimeException {
    public DemandeIntrouvableException(String reference) {
        super("Aucune demande avec la référence " + reference + ".");
    }
}
