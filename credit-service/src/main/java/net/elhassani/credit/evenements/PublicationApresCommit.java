package net.elhassani.credit.evenements;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** N'envoie l'événement qu'une fois la demande réellement enregistrée en base. */
@Component
public class PublicationApresCommit {

    private final EnvoiEvenement envoi;

    public PublicationApresCommit(EnvoiEvenement envoi) {
        this.envoi = envoi;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(EvenementCredit evenement) {
        envoi.envoyer(evenement);
    }
}
