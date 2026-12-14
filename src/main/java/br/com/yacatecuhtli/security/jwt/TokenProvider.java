package br.com.yacatecuhtli.security.jwt;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import br.com.yacatecuhtli.core.service.DateService;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class TokenProvider {

    private final Logger log = LoggerFactory.getLogger(TokenProvider.class);

    private static final String AUTHORITIES_KEY = "auth";

    @Value("${application.jwt.secret-key}")
    private String secretKey;

    @Value("${application.jwt.token-validity-in-seconds}")
    private long tokenValidityInSeconds;

    @Value("${application.jwt.token-validity-in-seconds-for-remember-me}")
    private long tokenValidityInSecondsForRememberMe;

    @Resource
    private DateService dateService;

    public String createToken(Authentication authentication, Boolean rememberMe) {
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Date now = dateService.getNow();
        Date validity;
        if (rememberMe) {
            validity = dateService.addSecondsToDate(now, this.tokenValidityInSecondsForRememberMe);
        } else {
            validity = dateService.addSecondsToDate(now, this.tokenValidityInSeconds);
        }

        return Jwts.builder()
                .subject(authentication.getName())
                .claim(AUTHORITIES_KEY, authorities)
                .signWith(this.getSigningKey(), Jwts.SIG.HS512)
                .expiration(validity)
                .compact();
    }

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

    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().verifyWith(this.getSigningKey()).build().parseSignedClaims(authToken);
            return true;
        } catch (SignatureException e) {
            log.info("Invalid JWT signature: " + e.getMessage());
            return false;
        }
    }

    public byte[] getSecretKey() {
        return secretKey.getBytes(StandardCharsets.UTF_8);
    }

    private SecretKey getSigningKey() {
        // Raw bytes of the configured string, the same way zacatzontli signs its HS256 tokens.
        return Keys.hmacShaKeyFor(this.getSecretKey());
    }

}
