package edu.fra.uas.google_auth_service.dto;

public class TokenRequest {
    public String code;
    public String state;
    public String codeVerifier;
    public String redirectUri;

    public TokenRequest(String code, String state, String codeVerifier, String redirectUri) {
        this.code = code;
        this.state = state;
        this.codeVerifier = codeVerifier;
        this.redirectUri = redirectUri;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public void setRedirectUri(String redirectUri) {
        this.redirectUri = redirectUri;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCodeVerifier() {
        return codeVerifier;
    }

    public void setCodeVerifier(String codeVerifier) {
        this.codeVerifier = codeVerifier;
    }
}
