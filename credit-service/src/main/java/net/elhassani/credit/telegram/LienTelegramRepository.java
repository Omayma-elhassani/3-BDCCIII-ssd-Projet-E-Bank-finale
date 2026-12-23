package net.elhassani.credit.telegram;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LienTelegramRepository extends JpaRepository<LienTelegram, Long> {
    Optional<LienTelegram> findByClientId(String clientId);
}
