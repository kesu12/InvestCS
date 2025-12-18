package com.example.InvestCS.service;

import com.example.InvestCS.config.SteamConfig;
import com.example.InvestCS.dto.SteamApiResponse;
import com.example.InvestCS.dto.SteamUserDto;
import com.example.InvestCS.exception.SteamAuthenticationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Service
public class SteamAuthenticationService {
    
    private static final Logger logger = LoggerFactory.getLogger(SteamAuthenticationService.class);
    private static final String STEAM_ID_PATTERN = "https://steamcommunity.com/openid/id/(\\d+)";
    private static final Pattern STEAM_ID_REGEX = Pattern.compile(STEAM_ID_PATTERN);
    
    private final SteamConfig steamConfig;
    private final WebClient webClient;
    
    @Autowired
    public SteamAuthenticationService(SteamConfig steamConfig, WebClient webClient) {
        this.steamConfig = steamConfig;
        this.webClient = webClient;
    }
    
    
    public String generateLoginUrl(String returnUrl) {
        try {
            String encodedReturnUrl = URLEncoder.encode(returnUrl, StandardCharsets.UTF_8);
            String realm = URLEncoder.encode(getRealm(returnUrl), StandardCharsets.UTF_8);
            
            return steamConfig.getOpenidUrl() + "/login" +
                    "?openid.ns=" + URLEncoder.encode("http://specs.openid.net/auth/2.0", StandardCharsets.UTF_8) +
                    "&openid.mode=checkid_setup" +
                    "&openid.return_to=" + encodedReturnUrl +
                    "&openid.realm=" + realm +
                    "&openid.identity=" + URLEncoder.encode("http://specs.openid.net/auth/2.0/identifier_select", StandardCharsets.UTF_8) +
                    "&openid.claimed_id=" + URLEncoder.encode("http://specs.openid.net/auth/2.0/identifier_select", StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("Error generating Steam login URL", e);
            throw new SteamAuthenticationException("Failed to generate Steam login URL", e);
        }
    }
    
    
    public String validateAndExtractSteamId(Map<String, String> openIdParams) {
        try {
            
            if (!validateOpenIdResponse(openIdParams)) {
                throw new SteamAuthenticationException("Steam OpenID validation failed");
            }
            
            
            String claimedId = openIdParams.get("openid.claimed_id");
            if (claimedId == null || claimedId.isEmpty()) {
                throw new SteamAuthenticationException("No claimed_id in Steam response");
            }
            
            Matcher matcher = STEAM_ID_REGEX.matcher(claimedId);
            if (!matcher.find()) {
                throw new SteamAuthenticationException("Invalid Steam ID format in claimed_id");
            }
            
            String steamId = matcher.group(1);
            logger.info("Successfully extracted Steam ID: {}", steamId);
            return steamId;
            
        } catch (SteamAuthenticationException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error validating Steam OpenID response", e);
            throw new SteamAuthenticationException("Failed to validate Steam response", e);
        }
    }
    
    
    public SteamUserDto fetchUserInfo(String steamId) {
        try {
            String url = steamConfig.getApiUrl() + "/ISteamUser/GetPlayerSummaries/v0002/" +
                    "?key=" + steamConfig.getApiKey() +
                    "&steamids=" + steamId;
            
            SteamApiResponse response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(SteamApiResponse.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            if (response == null || response.getResponse() == null || 
                response.getResponse().getPlayers() == null || 
                response.getResponse().getPlayers().isEmpty()) {
                throw new SteamAuthenticationException("No user data returned from Steam API");
            }
            
            SteamUserDto userDto = response.getResponse().getPlayers().get(0);
            logger.info("Successfully fetched user info for Steam ID: {}", steamId);
            return userDto;
            
        } catch (WebClientResponseException e) {
            logger.error("Steam API error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new SteamAuthenticationException("Steam API request failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error fetching user info from Steam API", e);
            throw new SteamAuthenticationException("Failed to fetch user information", e);
        }
    }
    
    
    private boolean validateOpenIdResponse(Map<String, String> params) {
        try {
            
            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            
            
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getKey().startsWith("openid.")) {
                    formData.add(entry.getKey(), entry.getValue());
                }
            }
            formData.set("openid.mode", "check_authentication");
            
            
            String response = webClient.post()
                    .uri(steamConfig.getOpenidUrl() + "/login")
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            boolean isValid = response != null && response.contains("is_valid:true");
            logger.debug("Steam OpenID validation result: {}", isValid);
            return isValid;
            
        } catch (Exception e) {
            logger.error("Error validating OpenID response with Steam", e);
            return false;
        }
    }
    
    
    private String getRealm(String returnUrl) {
        try {
            java.net.URL url = new java.net.URL(returnUrl);
            return url.getProtocol() + "://" + url.getHost() + 
                   (url.getPort() != -1 ? ":" + url.getPort() : "");
        } catch (Exception e) {
            logger.warn("Could not parse return URL for realm, using default", e);
            return "http://localhost:8080";
        }
    }
}

