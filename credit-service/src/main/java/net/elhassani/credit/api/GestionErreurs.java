package net.elhassani.credit.api;

import net.elhassani.credit.domaine.DemandeDejaTraiteeException;
import net.elhassani.credit.domaine.DemandeIntrouvableException;
import net.elhassani.credit.domaine.DemandeInvalideException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(DemandeIntrouvableException.class)
    ProblemDetail introuvable(DemandeIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(DemandeInvalideException.class)
    ProblemDetail invalide(DemandeInvalideException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DemandeDejaTraiteeException.class)
    ProblemDetail dejaTraitee(DemandeDejaTraiteeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail decisionConcurrente() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Un autre conseiller vient de traiter cette demande.");
    }
}
