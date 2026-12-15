package br.com.yacatecuhtli.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class PermissionTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StringRedisTemplate redis;

    @Value("${application.jwt.secret-key}")
    private String secretKey;

    private final ValueOperations<String, String> values = mock();

    @BeforeEach
    public void stubRedis() {
        when(redis.opsForValue()).thenReturn(values);
    }

    @Test
    public void shouldRejectARequestWithoutATokenOrASession() throws Exception {
        mvc.perform(get("/api/accounts")).andExpect(status().isUnauthorized());
        mvc.perform(as(get("/api/accounts"))).andExpect(status().isUnauthorized());
        // the UI has to be able to read the refusal
        mvc.perform(get("/api/accounts").header("Origin", "http://ui.test"))
                .andExpect(header().string("Access-Control-Allow-Origin", "*"));
    }

    @Test
    public void shouldAllowOnlyWhatTheSessionLists() throws Exception {
        when(values.get("auth::1")).thenReturn(
                "{\"user_id\":\"1\",\"role\":\"x\",\"permissions\":[\"finance.account.read\",\"finance.entry.create\"]}");

        mvc.perform(as(get("/api/accounts"))).andExpect(status().isOk());
        mvc.perform(as(delete("/api/accounts/1"))).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/budget-groups"))).andExpect(status().isForbidden());
        mvc.perform(as(post("/api/entries/1/execute"))).andExpect(status().isForbidden());
        mvc.perform(as(get("/api/unlisted"))).andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder as(MockHttpServletRequestBuilder request) {
        String token = Jwts.builder()
                .claim("user_id", 1)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
                .compact();
        return request.header("Authorization", "Bearer " + token);
    }

}
