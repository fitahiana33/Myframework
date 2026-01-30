package com.nandrianina.framework.exception;

/**
 * Exception levée lorsqu'un utilisateur n'est pas autorisé à accéder à une ressource.
 */
public class AuthException extends RuntimeException {
    
    private final int statusCode;
    private final String redirectUrl;
    
    public AuthException(String message) {
        super(message);
        this.statusCode = 403; // Forbidden par défaut
        this.redirectUrl = null;
    }
    
    public AuthException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.redirectUrl = null;
    }
    
    public AuthException(String message, String redirectUrl) {
        super(message);
        this.statusCode = 403;
        this.redirectUrl = redirectUrl;
    }
    
    public int getStatusCode() {
        return statusCode;
    }
    
    public String getRedirectUrl() {
        return redirectUrl;
    }
}
