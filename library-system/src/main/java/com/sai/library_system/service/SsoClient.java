package com.sai.library_system.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SsoClient {

    @Value("${sso.server-url}")
    private String ssoServerUrl;

    @Value("${sso.client-id}")
    private String clientId;

    @Value("${sso.client-secret}")
    private String clientSecret;

    @Value("${sso.redirect-uri}")
    private String redirectUri;

    private final RestTemplate restTemplate;

    public String getAuthCode(String email, String password, String state) {
        Map<String, String> request = new HashMap<>();
        request.put("clientId", clientId);
        request.put("redirectUri", redirectUri);
        request.put("email", email);
        request.put("password", password);
        request.put("scope", "read:profile");
        request.put("state", state);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                ssoServerUrl + "/oauth/authorize", entity, Map.class
        );

        return (String) response.getBody().get("code");
    }

    public Map exchangeCodeForToken(String code) {
        Map<String, String> request = new HashMap<>();
        request.put("grantType", "authorization_code");
        request.put("code", code);
        request.put("clientId", clientId);
        request.put("clientSecret", clientSecret);
        request.put("redirectUri", redirectUri);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                ssoServerUrl + "/oauth/token", entity, Map.class
        );

        return response.getBody();
    }

    public Map getUserInfo(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                ssoServerUrl + "/auth/userinfo",
                HttpMethod.GET, entity, Map.class
        );

        return response.getBody();
    }
}