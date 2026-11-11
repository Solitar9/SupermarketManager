package com.src.Util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.src.Entity.User;
import com.src.Exception.UserFriendlyException;
import com.src.Shared.HttpRequest.Error.ErrorCodes;
import java.time.Duration;
import java.time.Instant;

public class JwtProvider {

    private static final String ISSUER = "supermarket-api";
    private static final String CLAIM_USERNAME = "username";

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final Duration ttl;

    public JwtProvider(String secret, Duration ttl) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).withIssuer(ISSUER).build();
        this.ttl = ttl;
    }

    // subject của token là id user
    public String generateToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(String.valueOf(user.getId()))
                .withClaim(CLAIM_USERNAME, user.getUsername())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(ttl))
                .sign(algorithm);
    }

    public long getExpiresInSeconds() {
        return ttl.toSeconds();
    }

    // Trả về id người dùng nếu token hợp lệ
    public Long verify(String token) {
        try {
            return Long.valueOf(verifier.verify(token).getSubject());
        } catch (JWTVerificationException | NumberFormatException e) {
            throw new UserFriendlyException(ErrorCodes.UNAUTHORIZED, "Token không hợp lệ hoặc đã hết hạn");
        }
    }
}
