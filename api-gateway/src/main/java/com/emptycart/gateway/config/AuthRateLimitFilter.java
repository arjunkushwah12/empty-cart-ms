package com.emptycart.gateway.config;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private  static  final Set<String> LIMITED_PATHS = Set.of(
            "api/v1/auth/login",
            "api/v1/auth/register"
    );

    private static final class Window {
        final long startMs;
        int count;
        Window(long startMs) {
            this.startMs = startMs;
        }
    }

    private final int maxRequests;
    private final long windowMs;
    private final ConcurrentHashMap<String, Window> buckets = new ConcurrentHashMap<>();
    public AuthRateLimitFilter(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !"POST".equalsIgnoreCase(request.getMethod())
                || !LIMITED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        long now = System.currentTimeMillis();
        if(buckets.size()> 1000){
            buckets.entrySet().removeIf(e -> now - e.getValue().startMs >= windowMs);
        }

        String key = request.getRemoteAddr() + ":" + request.getRequestURI();
        boolean[] allowed =  {true};
        long[] retryAfterSec = {1L};

        buckets.compute(key, (k,w) -> {
            if(w==null || now - w.startMs >= windowMs){
                Window fresh = new Window(now);
                fresh.count = 1;
                return fresh;
            }
            if(w.count >= maxRequests){
                allowed[0] = false;
                retryAfterSec[0] = Math.max(1L, (windowMs -(now - w.startMs)+ 999L)/1000L);
                return w;
            }
            w.count++;
            return w;
        });
        if(allowed[0]){
            chain.doFilter(request, response);
            return;
        }
        String requestId = MDC.get("correlationId");
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After",String.valueOf(retryAfterSec[0]));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(String.format(
                "{\"timestamp\":\"%s\",\"status\":429,\"error\":\"Too Many Requests\","
                        + "\"message\":\"Too many authentication attempts. Try again later.\","
                        + "\"path\":\"%s\",\"errors\":null,\"requestId\":%s}",
                Instant.now(),
                escape(request.getRequestURI()),
                requestId == null ? "null" : "\"" + escape(requestId) + "\""
        ));
    }

    private static String escape(String value) {
        return value.replace("\\","\\\\").replace("\"","\\\"");
    }

}
