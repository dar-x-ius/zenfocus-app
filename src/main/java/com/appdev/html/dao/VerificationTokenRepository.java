package com.appdev.html.dao;

import com.appdev.html.model.VerificationToken;
import com.appdev.html.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByCode(String code);
    Optional<VerificationToken> findByUser(User user);
    Optional<VerificationToken> findByCodeAndUser(String code, User user);
}
