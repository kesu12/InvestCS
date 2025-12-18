package com.example.InvestCS.controller;

import com.example.InvestCS.dto.AuthenticationResponse;
import com.example.InvestCS.dto.SteamUserDto;
import com.example.InvestCS.dto.TokenRefreshRequest;
import com.example.InvestCS.dto.TokenRefreshResponse;
import com.example.InvestCS.dto.UserInfoDto;
import com.example.InvestCS.entity.User;
import com.example.InvestCS.exception.SteamAuthenticationException;
import com.example.InvestCS.repository.UserRepository;
import com.example.InvestCS.security.JwtUtil;
import com.example.InvestCS.service.SteamAuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private SteamAuthenticationService steamAuthService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;
    
    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;

    @PostMapping("/login/steam")
    public ResponseEntity<Map<String, String>> initiateLogin(HttpServletRequest request) {
        try {
            String baseUrl = getBaseUrl(request);
            String returnUrl = baseUrl + "/api/auth/callback/steam";
            
            String loginUrl = steamAuthService.generateLoginUrl(returnUrl);
            
            Map<String, String> response = new HashMap<>();
            response.put("login_url", loginUrl);
            response.put("message", "Redirect to Steam for authentication");
            
            logger.info("Generated Steam login URL for authentication");
            return ResponseEntity.ok(response);
            
        } catch (SteamAuthenticationException e) {
            logger.error("Failed to generate Steam login URL", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "authentication_failed");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    

    @GetMapping("/callback/steam")
    public ResponseEntity<?> handleCallback(HttpServletRequest request) {
        try {
            Map<String, String> openIdParams = extractOpenIdParams(request);

            String steamId = steamAuthService.validateAndExtractSteamId(openIdParams);

            SteamUserDto steamUser = steamAuthService.fetchUserInfo(steamId);

            User user = createOrUpdateUser(steamId, steamUser);

            String accessToken = jwtUtil.generateTokenWithUserClaims(user);
            String refreshToken = jwtUtil.generateRefreshToken(steamId);

            UserInfoDto userInfo = UserInfoDto.builder()
                    .steamId(user.getSteamId())
                    .username(user.getDisplayUsername())
                    .avatarUrl(user.getAvatarUrl())
                    .createdAt(user.getCreatedAt())
                    .lastLoginAt(user.getLastLoginAt())
                    .build();
            
            AuthenticationResponse authResponse = AuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration / 1000) 
                    .userInfo(userInfo)
                    .build();
            
            logger.info("Successfully authenticated user with Steam ID: {}", steamId);
            
            return ResponseEntity.ok(authResponse);
            
        } catch (SteamAuthenticationException e) {
            logger.error("Steam authentication failed", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "authentication_failed");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            logger.error("Unexpected error during authentication", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "internal_error");
            error.put("message", "An unexpected error occurred during authentication");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        try {
            String token = extractTokenFromRequest(request);
            if (token != null) {
                jwtUtil.blacklistToken(token);
                logger.info("Token successfully blacklisted for logout");
            }

            SecurityContextHolder.clearContext();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Successfully logged out");
            response.put("status", "success");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error during logout", e);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Logout completed with warnings");
            response.put("status", "partial_success");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            
            if (!jwtUtil.validateRefreshToken(refreshToken)) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "invalid_refresh_token");
                error.put("message", "Invalid or expired refresh token");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }

            String newAccessToken = jwtUtil.refreshAccessToken(refreshToken);

            String steamId = jwtUtil.extractUsername(refreshToken);
            String newRefreshToken = jwtUtil.generateRefreshToken(steamId);

            jwtUtil.blacklistToken(refreshToken);
            
            TokenRefreshResponse response = new TokenRefreshResponse(
                newAccessToken, 
                newRefreshToken, 
                jwtExpiration / 1000
            );
            
            logger.info("Successfully refreshed token for Steam ID: {}", steamId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Token refresh failed", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "refresh_failed");
            error.put("message", "Failed to refresh token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
    }
    

    @GetMapping("/user")
    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "not_authenticated");
                error.put("message", "User is not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            String steamId = authentication.getName();
            User user = userRepository.findBySteamId(steamId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            UserInfoDto userInfo = UserInfoDto.builder()
                    .steamId(user.getSteamId())
                    .username(user.getDisplayUsername())
                    .avatarUrl(user.getAvatarUrl())
                    .createdAt(user.getCreatedAt())
                    .lastLoginAt(user.getLastLoginAt())
                    .build();
            
            return ResponseEntity.ok(userInfo);
            
        } catch (Exception e) {
            logger.error("Error getting current user", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "user_fetch_failed");
            error.put("message", "Failed to fetch user information");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    
    private Map<String, String> extractOpenIdParams(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values.length > 0) {
                params.put(key, values[0]);
            }
        });
        return params;
    }
    
    
    private User createOrUpdateUser(String steamId, SteamUserDto steamUser) {
        return userRepository.findBySteamId(steamId)
                .map(existingUser -> {
                    
                    existingUser.setUsername(steamUser.getUsername());
                    existingUser.setAvatarUrl(steamUser.getAvatarFullUrl());
                    existingUser.updateLastLogin();
                    return userRepository.save(existingUser);
                })
                .orElseGet(() -> {
                    
                    User newUser = User.builder()
                            .steamId(steamId)
                            .username(steamUser.getUsername())
                            .avatarUrl(steamUser.getAvatarFullUrl())
                            .createdAt(LocalDateTime.now())
                            .lastLoginAt(LocalDateTime.now())
                            .build();
                    return userRepository.save(newUser);
                });
    }
    
    
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        String contextPath = request.getContextPath();
        
        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);
        
        if ((scheme.equals("http") && serverPort != 80) || 
            (scheme.equals("https") && serverPort != 443)) {
            url.append(":").append(serverPort);
        }
        
        url.append(contextPath);
        return url.toString();
    }
    
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}

