package com.example.gep.infrastructure.security;

import com.example.gep.application.auth.AccessToken;
import com.example.gep.application.auth.port.AccessTokenIssuer;
import com.example.gep.domain.user.UserAccount;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/**
 * Adapter for the {@link AccessTokenIssuer} port: issues a signed JWT.
 *
 * <p>Claims: {@code sub} = user id, {@code email}, {@code name} and {@code roles}. The frontend reads
 * {@code exp} to log out when the token expires; it gets the user details from {@code /api/auth/me}.
 */
@Component
class JwtAccessTokenIssuer implements AccessTokenIssuer {

    private final JwtEncoder encoder;
    private final JwtProperties properties;
    private final Clock clock;

    JwtAccessTokenIssuer(JwtEncoder encoder, JwtProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public AccessToken issue(UserAccount account) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.ttl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(String.valueOf(account.getId()))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("email", account.getEmail().value())
                .claim("name", account.getDisplayName())
                .claim(JwtConfig.ROLES_CLAIM, List.of(account.getRole().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AccessToken(token, expiresAt);
    }
}
