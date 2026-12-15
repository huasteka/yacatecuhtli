package br.com.yacatecuhtli.security.jwt;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class TokenProvider {

    private static final String AUTHORITIES_KEY = "auth";

    @Value("${application.jwt.secret-key}")
    private String secretKey;

    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(this.getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object authoritiesList = claims.get(AUTHORITIES_KEY);
        Collection<? extends GrantedAuthority> authorities = Optional.ofNullable(authoritiesList)
                .map(auth -> Arrays.asList(auth.toString().split(",")))
                .orElseGet(ArrayList::new)
                .stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        Object userId = claims.get("user_id");
        User principal = new User(userId.toString(), "", authorities);

        return new UsernamePasswordAuthenticationToken(principal, "", authorities);
    }

    public byte[] getSecretKey() {
        return secretKey.getBytes(StandardCharsets.UTF_8);
    }

    private SecretKey getSigningKey() {
        // Raw bytes of the configured string, the same way zacatzontli signs its HS256 tokens.
        return Keys.hmacShaKeyFor(this.getSecretKey());
    }

}
