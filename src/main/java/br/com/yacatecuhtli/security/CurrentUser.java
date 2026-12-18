package br.com.yacatecuhtli.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/** The id zacatzontli put in the token of the request being served. */
public final class CurrentUser {

    private CurrentUser() {
    }

    /** Null outside a signed-in request. */
    public static Integer id() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails user
                && user.getUsername().matches("\\d+")) {
            return Integer.valueOf(user.getUsername());
        }
        return null;
    }

}
