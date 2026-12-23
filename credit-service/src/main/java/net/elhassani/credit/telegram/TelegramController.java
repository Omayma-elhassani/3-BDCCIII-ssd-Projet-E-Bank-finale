package net.elhassani.credit.telegram;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/telegram")
public class TelegramController {

    public record CodeVue(String code, Instant expiration) { }

    public record LienVue(boolean lie) { }

    private final LiaisonService liaison;

    public TelegramController(LiaisonService liaison) {
        this.liaison = liaison;
    }

    @PostMapping("/code")
    public CodeVue code(@AuthenticationPrincipal Jwt jwt) {
        var code = liaison.genererCode(jwt.getSubject());
        return new CodeVue(code.getCode(), code.getExpiration());
    }

    @GetMapping("/lien")
    public LienVue lien(@AuthenticationPrincipal Jwt jwt) {
        return new LienVue(liaison.estLie(jwt.getSubject()));
    }
}
