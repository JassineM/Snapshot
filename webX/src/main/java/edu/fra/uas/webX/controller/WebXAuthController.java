package edu.fra.uas.webX.controller;

import edu.fra.uas.webX.service.TokenStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.view.RedirectView;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebXAuthController {

    @Value("${api.gateway.base-url:http://localhost:8081}")
    private String apiGatewayBaseUrl;

    // Dies ist die URL, unter der DIESE webX Anwendung erreichbar ist
    @Value("${app.base-url:http://localhost:8080}") 
    private String appBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final TokenStorageService tokenStorageService;

    public WebXAuthController(TokenStorageService tokenStorageService) {
        this.tokenStorageService = tokenStorageService;
    }

    /**
     * Startet den Login-Prozess.
     * Ruft den Auth-Service via Gateway auf, um die Google-Login-URL und PKCE-Daten zu erhalten.
     */
    @GetMapping("/login")
    public RedirectView login() {
        String callbackUrl = appBaseUrl + "/callback";
        // Anfrage an API Gateway -> Google Auth Service
        String url = apiGatewayBaseUrl + "/api/auth/login?redirect_uri=" + callbackUrl;

        try {
            // Wir erwarten eine Map mit authorizationUrl, state, codeVerifier
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, String> body = response.getBody();

            if (body != null && body.containsKey("authorizationUrl")) {
                // WICHTIG: Den Code Verifier für den späteren Token-Austausch speichern
                String codeVerifier = body.get("codeVerifier");
                tokenStorageService.saveCodeVerifier(codeVerifier);

                // Den User zu Google weiterleiten
                return new RedirectView(body.get("authorizationUrl"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new RedirectView("/error?message=login_failed");
    }

    /**
     * Callback von Google.
     * Tauscht den Authorization Code gegen ein JWT Token via API Gateway.
     */
    @GetMapping("/callback")
    public RedirectView callback(@RequestParam String code, @RequestParam String state) {
        String callbackUrl = appBaseUrl + "/callback";
        String tokenUrl = apiGatewayBaseUrl + "/api/auth/token";
        String codeVerifier = tokenStorageService.getCodeVerifier();

        if (codeVerifier == null) {
            return new RedirectView("/error?message=session_expired");
        }

        try {
            // Payload für den Token-Austausch
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("code", code);
            requestBody.put("state", state);
            requestBody.put("codeVerifier", codeVerifier);
            requestBody.put("redirectUri", callbackUrl);

            // POST an API Gateway -> Google Auth Service
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, requestBody, Map.class);
            Map body = response.getBody();

            if (body != null && body.containsKey("accessToken")) {
                String accessToken = (String) body.get("accessToken");
                
                // Token sicher speichern
                tokenStorageService.saveToken(accessToken);
                
                // Weiterleitung zur Startseite oder Dashboard
                return new RedirectView("/dashboard"); 
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new RedirectView("/error?message=token_exchange_failed");
    }
}
