package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.LoginUseCase;
import com.kubemanager.auth.application.port.in.LogoutUseCase;
import com.kubemanager.auth.application.port.in.RefreshTokenUseCase;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.SessionPersistencePort;
import com.kubemanager.auth.application.port.out.TokenStorePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.event.LoginFailed;
import com.kubemanager.auth.domain.event.UserLoggedIn;
import com.kubemanager.auth.domain.exception.AuthErrorCode;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.security.jwt.JwtClaims;
import com.kubemanager.common.security.jwt.JwtProperties;
import com.kubemanager.common.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService implements LoginUseCase, RefreshTokenUseCase, LogoutUseCase {

    private final UserPersistencePort userPersistence;
    private final RolePersistencePort rolePersistence;
    private final SessionPersistencePort sessionPersistence;
    private final TokenStorePort tokenStore;
    private final AuthEventPort eventPort;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResult login(LoginCommand command) {
        var userOpt = userPersistence.findByUsername(command.username());
        if (userOpt.isEmpty()) {
            eventPort.publish(new LoginFailed(command.username(), command.ipAddress(), "USER_NOT_FOUND"));
            throw new KmException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        User user = userOpt.get();

        if (user.isLocked()) {
            eventPort.publish(new LoginFailed(command.username(), command.ipAddress(), "ACCOUNT_LOCKED"));
            throw new KmException(AuthErrorCode.ACCOUNT_LOCKED);
        }

        if (user.status() == UserStatus.INACTIVE || user.deletedAt() != null) {
            eventPort.publish(new LoginFailed(command.username(), command.ipAddress(), "ACCOUNT_DISABLED"));
            throw new KmException(AuthErrorCode.ACCOUNT_DISABLED);
        }

        if (!passwordEncoder.matches(command.password(), user.passwordHash())) {
            User updatedUser = user.withFailedLogin();
            userPersistence.save(updatedUser);
            eventPort.publish(new LoginFailed(command.username(), command.ipAddress(), "INVALID_PASSWORD"));
            throw new KmException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        // Success: reset failed count, update last login
        User successUser = user.withLoginSuccess();
        userPersistence.save(successUser);

        List<String> roles = rolePersistence.findBindingsByUserId(user.id()).stream()
                .map(rb -> {
                    var role = rolePersistence.findById(rb.roleId());
                    return role.map(r -> r.name()).orElse(null);
                })
                .filter(java.util.Objects::nonNull)
                .toList();

        var claims = new JwtClaims(user.id().toString(), user.username(), roles);
        String accessToken = jwtTokenProvider.generateAccessToken(claims);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.id().toString());

        sessionPersistence.saveSession(
                user.id(),
                hashToken(refreshToken),
                command.ipAddress(),
                command.userAgent(),
                Instant.now().plusSeconds(jwtProperties.refreshExpiration())
        );

        eventPort.publish(new UserLoggedIn(user.id(), user.username(), command.ipAddress()));

        var userInfo = new UserInfo(user.id(), user.username(), user.email(), user.displayName(), roles);
        return new LoginResult(accessToken, refreshToken, userInfo);
    }

    @Override
    public RefreshResult refresh(RefreshCommand command) {
        if (!jwtTokenProvider.validateToken(command.refreshToken())) {
            throw new KmException(AuthErrorCode.REFRESH_TOKEN_INVALID);
        }

        String tokenHash = hashToken(command.refreshToken());
        var userIdOpt = sessionPersistence.findUserIdByRefreshTokenHash(tokenHash);
        if (userIdOpt.isEmpty()) {
            throw new KmException(AuthErrorCode.REFRESH_TOKEN_INVALID);
        }

        Long userId = userIdOpt.get();
        var userOpt = userPersistence.findById(userId);
        if (userOpt.isEmpty() || !userOpt.get().isActive()) {
            throw new KmException(AuthErrorCode.ACCOUNT_DISABLED);
        }

        User user = userOpt.get();

        // Revoke old session
        sessionPersistence.revokeByRefreshTokenHash(tokenHash);

        List<String> roles = rolePersistence.findBindingsByUserId(user.id()).stream()
                .map(rb -> rolePersistence.findById(rb.roleId()).map(r -> r.name()).orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();

        var claims = new JwtClaims(user.id().toString(), user.username(), roles);
        String newAccessToken = jwtTokenProvider.generateAccessToken(claims);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.id().toString());

        sessionPersistence.saveSession(
                user.id(),
                hashToken(newRefreshToken),
                null, null,
                Instant.now().plusSeconds(jwtProperties.refreshExpiration())
        );

        return new RefreshResult(newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            sessionPersistence.revokeByRefreshTokenHash(hashToken(refreshToken));
        }
        if (accessToken != null && !accessToken.isBlank()) {
            tokenStore.blacklistAccessToken(accessToken, jwtProperties.accessExpiration());
        }
    }

    static String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
