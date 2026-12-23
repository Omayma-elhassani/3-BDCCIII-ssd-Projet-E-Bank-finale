package net.elhassani.credit.telegram;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodeLiaisonRepository extends JpaRepository<CodeLiaison, String> {
    Optional<CodeLiaison> findByCode(String code);
}
