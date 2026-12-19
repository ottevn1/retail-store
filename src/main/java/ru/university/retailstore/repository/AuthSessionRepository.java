package ru.university.retailstore.repository;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import ru.university.retailstore.model.AuthSession;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByAccessHash(String hash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AuthSession s where s.refreshHash = :hash")
    Optional<AuthSession> findLockedByRefreshHash(String hash);
    @Modifying
    @Query("delete from AuthSession s where s.user.id = :userId")
    void deleteByUserId(Long userId);
}
