package com.nandrianina.framework.security;

import com.nandrianina.framework.annotation.Auth;
import com.nandrianina.framework.exception.AuthException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Gestionnaire de sécurité pour vérifier les autorisations au niveau méthode.
 * Inspiré de Spring Security.
 */
public class AuthManager {
    
    /**
     * Vérifie si la méthode est protégée par @Auth et si l'utilisateur a les droits.
     * 
     * @param method La méthode à exécuter
     * @param request La requête HTTP
     * @throws AuthException si l'accès est refusé
     */
    public static void checkAuthorization(Method method, HttpServletRequest request) throws AuthException {
        // Vérifier si la méthode a l'annotation @Auth
        if (!method.isAnnotationPresent(Auth.class)) {
            return; // Pas de protection, accès autorisé
        }
        
        Auth auth = method.getAnnotation(Auth.class);
        HttpSession session = request.getSession(false);
        
        String sessionAuthKey = auth.sessionAuthKey();
        String sessionRoleKey = auth.sessionRoleKey();
        String[] requiredRoles = auth.roles();
        String errorMessage = auth.message();
        
        // 1. Vérifier si l'utilisateur est authentifié
        if (session == null) {
            throw new AuthException("Non authentifié : Session inexistante. " + errorMessage, 401);
        }
        
        Object authValue = session.getAttribute(sessionAuthKey);
        if (authValue == null) {
            throw new AuthException("Non authentifié : Clé '" + sessionAuthKey + "' non trouvée en session. " + errorMessage, 401);
        }
        
        // 2. Si aucun rôle requis, l'utilisateur est juste authentifié = OK
        if (requiredRoles.length == 0) {
            return; // Authentifié suffit
        }
        
        // 3. Vérifier le rôle de l'utilisateur
        Object userRole = session.getAttribute(sessionRoleKey);
        if (userRole == null) {
            throw new AuthException("Rôle non défini : Clé '" + sessionRoleKey + "' non trouvée en session. " + errorMessage, 403);
        }
        
        String userRoleStr = userRole.toString();
        
        // 4. Vérifier si le rôle de l'utilisateur est dans la liste des rôles autorisés
        boolean hasRole = Arrays.stream(requiredRoles)
                .anyMatch(role -> role.equalsIgnoreCase(userRoleStr));
        
        if (!hasRole) {
            throw new AuthException("Accès refusé : Rôle '" + userRoleStr + "' non autorisé. Rôles requis : " 
                    + Arrays.toString(requiredRoles) + ". " + errorMessage, 403);
        }
        
        // Accès autorisé
    }
    
    /**
     * Vérifie si l'utilisateur est authentifié.
     */
    public static boolean isAuthenticated(HttpServletRequest request, String sessionAuthKey) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        return session.getAttribute(sessionAuthKey) != null;
    }
    
    /**
     * Récupère le rôle de l'utilisateur.
     */
    public static String getUserRole(HttpServletRequest request, String sessionRoleKey) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        Object role = session.getAttribute(sessionRoleKey);
        return role != null ? role.toString() : null;
    }
}
