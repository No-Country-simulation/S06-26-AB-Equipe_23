package br.com.appbit.appbit.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class RateLimitFilter extends OncePerRequestFilter {

    private static final long WINDOW_NANOS = TimeUnit.MINUTES.toNanos(1);
    private static final long CLEANUP_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(30);
    private static final int MAX_CLIENTS = 10_000;
    private static final Map<String, Integer> LIMITS = Map.of(
            "/login", 10,
            "/match", 30
    );

    private final Map<String, RequestWindow> windows = new java.util.HashMap<>();
    private long lastCleanupAt = System.nanoTime();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Integer limit = "POST".equalsIgnoreCase(request.getMethod())
                ? LIMITS.get(request.getServletPath())
                : null;

        if (limit == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientAddress = request.getRemoteAddr();
        String key = request.getServletPath() + "|" +
                (clientAddress == null || clientAddress.isBlank() ? "unknown" : clientAddress);
        long now = System.nanoTime();
        Decision decision = checkLimit(key, limit, now);

        if (!decision.allowed()) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", Long.toString(
                    Math.max(1, TimeUnit.NANOSECONDS.toSeconds(decision.retryAfterNanos()) + 1)));
            response.getWriter().write(
                    "{\"error\":\"Limite de requisições excedido. Tente novamente em instantes.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private synchronized Decision checkLimit(String key, int limit, long now) {
        cleanExpiredWindows(now);

        RequestWindow current = windows.get(key);
        if (current == null) {
            if (windows.size() >= MAX_CLIENTS) {
                return new Decision(false, WINDOW_NANOS);
            }
            windows.put(key, new RequestWindow(now, 1));
            return new Decision(true, 0);
        }

        long elapsed = now - current.startedAtNanos();
        if (elapsed >= WINDOW_NANOS) {
            windows.put(key, new RequestWindow(now, 1));
            return new Decision(true, 0);
        }
        if (current.requests() >= limit) {
            return new Decision(false, WINDOW_NANOS - elapsed);
        }

        windows.put(key, new RequestWindow(current.startedAtNanos(), current.requests() + 1));
        return new Decision(true, 0);
    }

    private void cleanExpiredWindows(long now) {
        if (now - lastCleanupAt < CLEANUP_INTERVAL_NANOS) {
            return;
        }
        windows.entrySet().removeIf(entry ->
                now - entry.getValue().startedAtNanos() >= WINDOW_NANOS);
        lastCleanupAt = now;
    }

    private record RequestWindow(long startedAtNanos, int requests) {
    }

    private record Decision(boolean allowed, long retryAfterNanos) {
    }
}
