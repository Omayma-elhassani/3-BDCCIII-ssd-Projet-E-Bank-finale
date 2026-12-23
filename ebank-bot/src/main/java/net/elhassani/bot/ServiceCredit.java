package net.elhassani.bot;

import java.math.BigDecimal;

public interface ServiceCredit {

    record Reponse(boolean succes, String message) { }

    Reponse lier(String code, long telegramId);
    Reponse deposer(long telegramId, BigDecimal montant, int dureeMois);
    Reponse suivre(long telegramId);
}
