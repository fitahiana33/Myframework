package com.nandrianina.framework.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation de sécurité au niveau méthode.
 * Inspirée de @PreAuthorize et @Secured de Spring Security.
 * 
 * Utilisation :
 * - @Auth : L'utilisateur doit juste être authentifié (peu importe le rôle)
 * - @Auth(roles = {"chef", "admin"}) : L'utilisateur doit avoir l'un de ces rôles
 * - @Auth(roles = {"chef"}, sessionRoleKey = "userRole") : Spécifie la clé de session pour le rôle
 * 
 * Le développeur peut configurer :
 * - sessionAuthKey : Clé de session pour vérifier l'authentification (défaut: "user")
 * - sessionRoleKey : Clé de session pour récupérer le rôle (défaut: "role")
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auth {
    
    /**
     * Liste des rôles autorisés à exécuter cette méthode.
     * Si vide, on vérifie juste que l'utilisateur est authentifié.
     */
    String[] roles() default {};
    
    /**
     * Clé de session utilisée pour vérifier si l'utilisateur est authentifié.
     * Par défaut : "user"
     * Si cette clé existe dans la session et n'est pas null, l'utilisateur est considéré authentifié.
     */
    String sessionAuthKey() default "user";
    
    /**
     * Clé de session utilisée pour récupérer le rôle de l'utilisateur.
     * Par défaut : "role"
     */
    String sessionRoleKey() default "role";
    
    /**
     * Message d'erreur personnalisé en cas d'accès refusé.
     * Par défaut : "Accès refusé"
     */
    String message() default "Accès refusé";
}
