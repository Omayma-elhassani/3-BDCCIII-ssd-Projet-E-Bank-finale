package net.elhassani.credit.domaine;

public class DemandeDejaTraiteeException extends RuntimeException {
    public DemandeDejaTraiteeException(String reference) {
        super("La demande " + reference + " a déjà été traitée.");
    }
}
