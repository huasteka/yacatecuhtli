package br.com.yacatecuhtli.security.jwt;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Component;

import br.com.yacatecuhtli.security.PermissionStore;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Resource;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@Component
public class TokenProvider {

    @Value("${application.jwt.secret-key}")
    private String secretKey;

    @Resource
    private PermissionStore permissionStore;

    public Authentication getAuthentication(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(this.getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String userId = claims.get("user_id").toString();

        // without a session in Redis the token alone is not enough
        return permissionStore.permissionsFor(userId)
                .map(permissions -> {
                    List<SimpleGrantedAuthority> authorities = permissions.stream().map(SimpleGrantedAuthority::new).toList();
                    User principal = new User(userId, "", authorities);
                    return new UsernamePasswordAuthenticationToken(principal, "", authorities);
                })
                .orElse(null);
    }

    public byte[] getSecretKey() {
        return secretKey.getBytes(StandardCharsets.UTF_8);
    }

    private SecretKey getSigningKey() {
        // Raw bytes of the configured string, the same way zacatzontli signs its HS256 tokens.
        return Keys.hmacShaKeyFor(this.getSecretKey());
    }

}
