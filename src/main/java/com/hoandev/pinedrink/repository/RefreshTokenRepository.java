package com.hoandev.pinedrink.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import com.hoandev.pinedrink.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for managing {@link RefreshToken} entities.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {

    /**
     * Finds a refresh token by its SHA-256 hash.
     *
     * @param tokenHash the hashed token value to search for
     * @return an {@link Optional} containing the token if found
     */
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    /**
     * Deletes all refresh tokens associated with a specific account.
     * Used when revoking all sessions (e.g., after password change).
     *
     * @param accountId the account ID
     */
    void deleteByAccountId(String accountId);

    /**
     * Thu hồi mọi phiên của tài khoản, trừ phiên đang dùng.
     *
     * @param accountId định danh tài khoản
     * @param keptTokenHash mã băm refresh token được giữ lại
     * @param revokedAt thời điểm thu hồi
     */
    @Modifying
    @Query("""
            UPDATE RefreshToken t SET t.revokedAt = :revokedAt
            WHERE t.account.id = :accountId AND t.revokedAt IS NULL AND t.tokenHash <> :keptTokenHash
            """)
    void revokeOthers(@Param("accountId") String accountId, @Param("keptTokenHash") String keptTokenHash,
                      @Param("revokedAt") LocalDateTime revokedAt);
}
