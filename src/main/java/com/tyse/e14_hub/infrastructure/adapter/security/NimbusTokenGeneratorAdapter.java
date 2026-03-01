package com.tyse.e14_hub.infrastructure.adapter.security;

import com.tyse.e14_hub.application.port.output.TokenGeneratorPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class NimbusTokenGeneratorAdapter implements TokenGeneratorPort {

    private final JwtEncoder jwtEncoder;
    private final long expirationMinutes;

    public NimbusTokenGeneratorAdapter(JwtEncoder jwtEncoder,
                                       @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.expirationMinutes = expirationMinutes;
    }

    @Override
    public String generateToken(String username, String rol) {
        var now = Instant.now();

        var claims = JwtClaimsSet.builder()
                .subject(username)
                .claim("rol", rol)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationMinutes * 60))
                .build();

        var header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
