package br.com.yacatecuhtli.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;

/**
 * Reads what zacatzontli stores in Redis about a signed-in user.
 */
@Component
public class PermissionStore {

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;

    public PermissionStore(StringRedisTemplate redis, JsonMapper jsonMapper) {
        this.redis = redis;
        this.jsonMapper = jsonMapper;
    }

    /** Empty when the user has no session. */
    public Optional<List<String>> permissionsFor(String userId) {
        return Optional.ofNullable(redis.opsForValue().get("auth::" + userId))
                .map(session -> jsonMapper.readValue(session, Session.class).permissions());
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Session(List<String> permissions) {
    }

}
