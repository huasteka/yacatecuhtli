package br.com.yacatecuhtli.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class JWTFilterTests {

    @Test
    public void shouldRejectUnreadableAndForgedTokens() throws Exception {
        TokenProvider tokenProvider = new TokenProvider();
        ReflectionTestUtils.setField(tokenProvider, "secretKey", "the-secret-of-this-test-32-bytes!");
        String forged = Jwts.builder()
                .claim("user_id", 1)
                .signWith(Keys.hmacShaKeyFor("some-other-secret-also-32-bytes!!".getBytes(StandardCharsets.UTF_8)))
                .compact();

        for (String token : new String[]{"abc", "a.b.c", forged}) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(JWTConfigurer.AUTHORIZATION_HEADER, "Bearer " + token);
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            new JWTFilter(tokenProvider).doFilter(request, response, chain);

            assertEquals(401, response.getStatus(), token);
            assertNull(chain.getRequest(), token);
        }
    }

}
