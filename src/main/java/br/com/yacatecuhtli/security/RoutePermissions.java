package br.com.yacatecuhtli.security;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.Optional;

/**
 * The permission each request needs: finance.&lt;object&gt;.&lt;action&gt;.
 */
final class RoutePermissions {

    private static final Map<String, String> OBJECTS = Map.of(
            "accounts", "account",
            "budget-categories", "budget_category",
            "budget-groups", "budget_group",
            "entries", "entry",
            "payment-types", "payment_type",
            "schedules", "schedule",
            "transfers", "transfer");

    private static final Map<String, String> ACTIONS = Map.of(
            "GET", "read",
            "HEAD", "read",
            "POST", "create",
            "PUT", "update",
            "PATCH", "update",
            "DELETE", "delete");

    private RoutePermissions() {
    }

    /** Empty for a route nobody listed, which is then refused. */
    static Optional<String> required(HttpServletRequest request) {
        // "", "api", "<object>", ...
        String[] path = request.getRequestURI().substring(request.getContextPath().length()).split("/");
        if (path.length < 3 || !OBJECTS.containsKey(path[2]) || !ACTIONS.containsKey(request.getMethod())) {
            return Optional.empty();
        }
        // executing a scheduled entry changes it, nothing new is created
        boolean execute = path[path.length - 1].equals("execute");
        String action = execute ? "update" : ACTIONS.get(request.getMethod());
        return Optional.of("finance." + OBJECTS.get(path[2]) + "." + action);
    }

}
