package com.ktiservice.notification_login;

import org.keycloak.Config;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventListenerProviderFactory;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;

public class LoginNotificationEventListenerProviderFactory implements EventListenerProviderFactory {

    // ✅ Lire depuis les variables d'environnement avec valeur par défaut
    private static final String PROVIDER_ID = System.getenv()
            .getOrDefault("PROVIDER_ID", "login-notification-provider");

    @Override
    public EventListenerProvider create(KeycloakSession session) {
        return new LoginNotificationEventListenerProvider(session);
    }

    @Override
    public void init(Config.Scope config) {
        // Configuration initiale si nécessaire
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
        // Post-initialisation si nécessaire
    }

    @Override
    public void close() {
        // Fermeture des ressources si nécessaire
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }
}
