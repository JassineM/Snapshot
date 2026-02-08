package edu.fra.uas.webX.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class TokenStorageService {

    private static final String ACCESS_TOKEN_KEY = "ACCESS_TOKEN";
    private static final String PKCE_VERIFIER_KEY = "PKCE_VERIFIER";

    private final HttpSession httpSession;

    public TokenStorageService(HttpSession httpSession) {
        this.httpSession = httpSession;
    }

    public void saveToken(String token) {
        httpSession.setAttribute(ACCESS_TOKEN_KEY, token);
    }

    public String getToken() {
        return (String) httpSession.getAttribute(ACCESS_TOKEN_KEY);
    }

    public void saveCodeVerifier(String verifier) {
        httpSession.setAttribute(PKCE_VERIFIER_KEY, verifier);
    }

    public String getCodeVerifier() {
        return (String) httpSession.getAttribute(PKCE_VERIFIER_KEY);
    }

    public void clear() {
        httpSession.removeAttribute(ACCESS_TOKEN_KEY);
        httpSession.removeAttribute(PKCE_VERIFIER_KEY);
    }

    public boolean isAuthenticated() {
        return getToken() != null;
    }
}
