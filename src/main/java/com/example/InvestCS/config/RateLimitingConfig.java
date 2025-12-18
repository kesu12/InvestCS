package com.example.InvestCS.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Configuration
public class RateLimitingConfig {
    
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final int MAX_AUTH_REQUESTS_PER_MINUTE = 10;
    private static final long WINDOW_SIZE_MILLIS = 60_000;
    
    private final ConcurrentHashMap<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();
    
    @Bean
    public OncePerRequestFilter rateLimitingFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, 
                                          HttpServletResponse response, 
                                          FilterChain filterChain) throws ServletException, IOException {
                
                String clientId = getClientIdentifier(request);
                String endpoint = request.getRequestURI();

                int maxRequests = isAuthEndpoint(endpoint) ? MAX_AUTH_REQUESTS_PER_MINUTE : MAX_REQUESTS_PER_MINUTE;
                
                if (!isRequestAllowed(clientId, maxRequests)) {
                    response.setStatus(429);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"error\":\"Rate limit exceeded\",\"message\":\"Too many requests. Please try again later.\"}"
                    );
                    return;
                }
                
                filterChain.doFilter(request, response);
            }
            
            private String getClientIdentifier(HttpServletRequest request) {
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
            
            private boolean isAuthEndpoint(String endpoint) {
                return endpoint.startsWith("/api/auth/");
            }
            
            private boolean isRequestAllowed(String clientId, int maxRequests) {
                long currentTime = System.currentTimeMillis();
                
                rateLimitMap.compute(clientId, (key, info) -> {
                    if (info == null) {
                        info = new RateLimitInfo();
                    }

                    if (currentTime - info.windowStart.get() > WINDOW_SIZE_MILLIS) {
                        info.windowStart.set(currentTime);
                        info.requestCount.set(0);
                    }
                    
                    return info;
                });
                
                RateLimitInfo info = rateLimitMap.get(clientId);
                return info.requestCount.incrementAndGet() <= maxRequests;
            }
        };
    }
    
    private static class RateLimitInfo {
        private final AtomicLong windowStart = new AtomicLong(System.currentTimeMillis());
        private final AtomicInteger requestCount = new AtomicInteger(0);
    }
}

