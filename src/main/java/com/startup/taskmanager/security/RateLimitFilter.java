package com.startup.taskmanager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int REQUEST_LIMIT = 100;
    private static final long WINDOW_SECONDS = 60;

    private final Map<String, RequestBucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String ip = request.getRemoteAddr();
        RequestBucket bucket = buckets.computeIfAbsent(ip, k -> new RequestBucket(Instant.now().getEpochSecond(), 0));

        synchronized (bucket) {
            long now = Instant.now().getEpochSecond();
            if (now - bucket.windowStart >= WINDOW_SECONDS) {
                bucket.windowStart = now;
                bucket.count = 0;
            }
            if (bucket.count >= REQUEST_LIMIT) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many requests\"}");
                return;
            }
            bucket.count++;
        }

        filterChain.doFilter(request, response);
    }

    private static class RequestBucket {
        long windowStart;
        int count;

        RequestBucket(long windowStart, int count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
