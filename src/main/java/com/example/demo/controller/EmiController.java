package com.example.demo.controller;

import org.springframework.http.HttpHeaders;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.demo.dto.EmiOptionsResponse;
import com.example.demo.service.EmiOptionsService;

import jakarta.servlet.http.HttpServletResponse;

@Controller 
@RequestMapping()
public class EmiController {
    private final EmiOptionsService emiOptionsService;
    private final JwtDecoder jwtDecoder;
    private final String loginPageUrl;

    public EmiController(
            EmiOptionsService emiOptionsService,
            JwtDecoder jwtDecoder,
            @Value("${app.login.page-url}") String loginPageUrl) {
        this.emiOptionsService = emiOptionsService;
        this.jwtDecoder = jwtDecoder;
        this.loginPageUrl = loginPageUrl;
    }

    @GetMapping("/products/{productId}/emi-options")
    public String getEmiOptions(
            @RequestParam(name = "token", required = false) String token,
            @PathVariable("productId") String productId,
            HttpServletResponse response,
            Model model) {
        try {
            System.out.println("Received request for EMI options with productId: " + productId + " and token: " + token);
            if (token == null || token.isBlank()) {
                return redirectToLogin(productId);
            }
            Jwt decodedJwt = jwtDecoder.decode(token);
            System.out.println("Decoded JWT: " + decodedJwt);
            String username = decodedJwt.getSubject();
            System.out.println("Extracted username from JWT: " + username);
            ResponseCookie cookie = ResponseCookie.from("AUTH_TOKEN", token)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(900)
                    .build();
                    System.out.println("Setting AUTH_TOKEN cookie");
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            model.addAttribute("username", username);
            // model.addAttribute("productId", productId);
            model.addAttribute("token", token);
            System.out.println("Fetching EMI options for productId: " + productId + " with token: " + token);
            UUID uuid = UUID.fromString(productId);
            EmiOptionsResponse emiresponse =emiOptionsService.getEmiOptions(uuid, token);
            System.out.println("EMI Options Response for productId: " + productId );
            model.addAttribute("emiResponse", emiresponse);
            return "emi-page";
        } catch (JwtException e) {
            System.out.println("Invalid or expired JWT: " + e.getMessage());
            System.out.println("Redirecting to login page for productId: " + productId);
            e.printStackTrace();
            return redirectToLogin(productId);
        }
    }

    private String redirectToLogin(String productId) {
        String redirectUrl = UriComponentsBuilder.fromUriString(loginPageUrl)
                .queryParam("productId", "{productId}")
                .encode()
                .buildAndExpand(productId)
                .toUriString();
        return "redirect:" + redirectUrl;
    }
}
