package com.sai.library_system.controller;

import com.sai.library_system.service.SsoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class LibraryController {

    private final SsoClient ssoClient;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        String email    = request.get("email");
        String password = request.get("password");

        // Step 1: Get auth code from SSO server
        String code = ssoClient.getAuthCode(email, password, "library-state-456");

        // Step 2: Exchange code for tokens
        Map tokens = ssoClient.exchangeCodeForToken(code);
        String accessToken = (String) tokens.get("accessToken");

        // Step 3: Get user info
        Map userInfo = ssoClient.getUserInfo(accessToken);

        // Step 4: Return dashboard data
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Library System!");
        response.put("user", userInfo);
        response.put("accessToken", accessToken);
        response.put("app", "Library System (port 8082)");
        return response;
    }

    @GetMapping("/books")
    public Map<String, Object> books(
            @RequestHeader("Authorization") String authHeader) {

        String accessToken = authHeader.substring(7);
        Map userInfo = ssoClient.getUserInfo(accessToken);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Library System - Available Books");
        response.put("user", userInfo);
        response.put("books", new String[]{
                "Clean Code - Robert Martin",
                "System Design Interview - Alex Xu",
                "Spring Boot in Action - Craig Walls"
        });
        response.put("app", "Library System (port 8082)");
        return response;
    }
}