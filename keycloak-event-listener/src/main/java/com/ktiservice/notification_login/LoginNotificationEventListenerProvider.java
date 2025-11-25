package com.ktiservice.notification_login;

import com.ktiservice.notification_login.dto.*;
import com.ktiservice.notification_login.utils.DateFormatter;
import com.ktiservice.notification_login.utils.DeviceDetector;
import com.ktiservice.notification_login.utils.GeoLocationService;
import com.ktiservice.notification_login.utils.PlatformDetector;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.jboss.logging.Logger;
import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class LoginNotificationEventListenerProvider implements EventListenerProvider {

    private static final Logger logger = Logger.getLogger(LoginNotificationEventListenerProvider.class);
    
    // ✅ Lire depuis les variables d'environnement avec valeurs par défaut
    private static final String NOTIFICATION_API_URL = System.getenv()
            .getOrDefault("NOTIFICATION_API_URL", "notifications.example.com/api/v1/notifications");
    
    private static final String DEVICE_API_URL = System.getenv()
            .getOrDefault("DEVICE_API_URL", "tokens.examples.com/api/v1/devices");
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Map<String, String> userDeviceMap = new HashMap<>();

    private final KeycloakSession session;

    public LoginNotificationEventListenerProvider(KeycloakSession session) {
        this.session = session;
    }

    @Override
    public void onEvent(Event event) {
        if (EventType.LOGIN.equals(event.getType())) {
            logger.info("LOGIN_NOTIFICATION: Login event detected for user: " + event.getUserId());
            handleLoginEvent(event);
        }
        
        if (EventType.LOGOUT.equals(event.getType())) {
            logger.info("LOGOUT_NOTIFICATION: Logout event detected for user: " + event.getUserId());
            handleLogoutEvent(event);
        }
    }

    @Override
    public void onEvent(AdminEvent adminEvent, boolean includeRepresentation) {
    }

    @Override
    public void close() {
    }

    private void handleLoginEvent(Event event) {
        try {
            RealmModel realm = session.realms().getRealm(event.getRealmId());
            UserModel user = session.users().getUserById(realm, event.getUserId());

            if (user == null) {
                logger.warn("LOGIN_NOTIFICATION: User not found: " + event.getUserId());
                return;
            }

            String userId = user.getId();
            String email = user.getEmail();
            String firstName = user.getFirstName();
            String lastName = user.getLastName();
            String phoneNumber = user.getFirstAttribute("phoneNumber");

            if (phoneNumber == null || phoneNumber.isEmpty()) {
                logger.warn("LOGIN_NOTIFICATION: phoneNumber attribute not found for user: " + userId);
                phoneNumber = "+237600000000";
            }

            String ipAddress = event.getIpAddress();
            
            // ✅ Récupérer le User-Agent depuis le contexte HTTP
            String userAgent = getUserAgentFromContext();
            
            logger.info("LOGIN_NOTIFICATION: IP Address: " + ipAddress);
            logger.info("LOGIN_NOTIFICATION: User-Agent: " + userAgent);
            
            String deviceToken = event.getDetails() != null ? event.getDetails().get("device_token") : null;
            if (deviceToken == null || deviceToken.isEmpty()) {
                deviceToken = "demo_device_token_" + UUID.randomUUID().toString();
            }

            String device = DeviceDetector.detectDevice(userAgent);
            String location = GeoLocationService.getLocationFromIp(ipAddress);
            
            // ✅ Formater la date en français
            String loginTime = Instant.ofEpochMilli(event.getTime()).toString();
            String loginTimeFrench = DateFormatter.formatToFrenchDateTime(loginTime);
            
            String expiresAt = Instant.ofEpochMilli(event.getTime()).plus(24, ChronoUnit.HOURS).toString();

            logger.info("LOGIN_NOTIFICATION: Device detected: " + device);
            logger.info("LOGIN_NOTIFICATION: Location detected: " + location);
            logger.info("LOGIN_NOTIFICATION: Login time (French): " + loginTimeFrench);

            String registeredDeviceId = registerDevice(userId, deviceToken, userAgent);
            
            if (registeredDeviceId != null) {
                userDeviceMap.put(userId, registeredDeviceId);
                logger.info("LOGIN_NOTIFICATION: Device registered with ID: " + registeredDeviceId);
            }

            NotificationRequest notificationRequest = buildNotificationRequest(
                    userId, email, phoneNumber, firstName, lastName,
                    deviceToken, device, location, loginTimeFrench, expiresAt
            );

            String jsonPayload = objectMapper.writeValueAsString(notificationRequest);
            logger.info("LOGIN_NOTIFICATION: Sending notification for user: " + email);

            //sendNotificationAsync(jsonPayload);

        } catch (Exception e) {
            logger.error("LOGIN_NOTIFICATION: Error processing login event", e);
        }
    }

    /**
     * ✅ Récupère le User-Agent depuis le contexte HTTP Keycloak
     */
    private String getUserAgentFromContext() {
        try {
            org.keycloak.http.HttpRequest httpRequest = session.getContext().getHttpRequest();
            if (httpRequest != null) {
                String userAgent = httpRequest.getHttpHeaders().getHeaderString("User-Agent");
                if (userAgent != null && !userAgent.isEmpty()) {
                    return userAgent;
                }
            }
        } catch (Exception e) {
            logger.warn("LOGIN_NOTIFICATION: Could not retrieve User-Agent from HTTP context", e);
        }
        
        return "Mozilla/5.0 (Unknown)";
    }

    private void handleLogoutEvent(Event event) {
        try {
            String userId = event.getUserId();
            logger.info("LOGOUT_NOTIFICATION: Processing logout for user: " + userId);

            String deviceId = userDeviceMap.get(userId);
            
            if (deviceId != null) {
                logger.info("LOGOUT_NOTIFICATION: Found deviceId: " + deviceId);
                deleteDevice(deviceId);
                userDeviceMap.remove(userId);
                logger.info("LOGOUT_NOTIFICATION: Device deletion completed for user: " + userId);
            } else {
                logger.warn("LOGOUT_NOTIFICATION: No device found for user: " + userId);
            }

        } catch (Exception e) {
            logger.error("LOGOUT_NOTIFICATION: Error processing logout event", e);
        }
    }

    private String registerDevice(String userId, String deviceToken, String userAgent) {
        try {
            String platform = PlatformDetector.detectPlatform(userAgent);
            String deviceModel = DeviceDetector.detectDevice(userAgent);
            String osVersion = PlatformDetector.detectOsVersion(userAgent);
            String appVersion = "1.0.0";

            DeviceRegistrationRequest request = new DeviceRegistrationRequest();
            request.setUserId(userId);
            request.setToken(deviceToken);
            request.setPlatform(platform);
            request.setDeviceModel(deviceModel);
            request.setOsVersion(osVersion);
            request.setAppVersion(appVersion);

            String jsonPayload = objectMapper.writeValueAsString(request);
            logger.info("DEVICE_REGISTRATION: Registering device for user: " + userId);

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost(DEVICE_API_URL);
                httpPost.setHeader("Content-Type", "application/json");
                httpPost.setEntity(new StringEntity(jsonPayload, ContentType.APPLICATION_JSON));

                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    int statusCode = response.getCode();
                    String responseBody = EntityUtils.toString(response.getEntity());

                    if (statusCode >= 200 && statusCode < 300) {
                        logger.info("DEVICE_REGISTRATION: Device registered successfully");
                        DeviceRegistrationResponse deviceResponse = objectMapper.readValue(responseBody, DeviceRegistrationResponse.class);
                        return deviceResponse.getId();
                    } else {
                        logger.error("DEVICE_REGISTRATION: Failed. Status: " + statusCode);
                        return null;
                    }
                }
            }

        } catch (Exception e) {
            logger.error("DEVICE_REGISTRATION: Error registering device", e);
            return null;
        }
    }

    private void deleteDevice(String deviceId) {
        try {
            String fullUrl = DEVICE_API_URL + "/" + deviceId;
            logger.info("DEVICE_DELETION: Deleting device at: " + fullUrl);

            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpDelete httpDelete = new HttpDelete(fullUrl);

                try (CloseableHttpResponse response = httpClient.execute(httpDelete)) {
                    int statusCode = response.getCode();
                    logger.info("DEVICE_DELETION: Response status: " + statusCode);

                    if (statusCode >= 200 && statusCode < 300) {
                        logger.info("DEVICE_DELETION: Device deleted successfully");
                    } else {
                        logger.error("DEVICE_DELETION: Failed. Status: " + statusCode);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("DEVICE_DELETION: Error deleting device", e);
        }
    }

    private NotificationRequest buildNotificationRequest(
            String userId, String email, String phoneNumber,
            String firstName, String lastName, String deviceToken,
            String device, String location, String loginTime, String expiresAt) {

        NotificationRequest request = new NotificationRequest();
        
        request.setEventId(UUID.randomUUID().toString());
        request.setSourceType("USER");
        request.setSourceId(userId);

        Recipient recipient = new Recipient();
        recipient.setUserId(userId);
        recipient.setEmail(email);
        recipient.setPhoneNumber(phoneNumber);
        recipient.setDeviceToken(deviceToken);
        recipient.setFirstName(firstName != null ? firstName : "User");
        recipient.setLastName(lastName != null ? lastName : "");
        recipient.setPreferredLanguage("fr");
        recipient.setTimezone("Africa/Douala");

        request.setRecipient(recipient);
        request.setChannels(Arrays.asList("WHATSAPP"));
        request.setTemplateType("USER_LOGIN");
        request.setPriority("CRITICAL");
        request.setScheduledAt(null);
        request.setExpiresAt(expiresAt);

        Map<String, Object> sourceData = new HashMap<>();
        sourceData.put("device", device);
        sourceData.put("location", location);
        sourceData.put("loginTime", loginTime); // ✅ Date formatée en français
        request.setSourceData(sourceData);

        request.setCustomData(null);

        return request;
    }

    private void sendNotificationAsync(String jsonPayload) {
        new Thread(() -> {
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                HttpPost httpPost = new HttpPost(NOTIFICATION_API_URL);
                httpPost.setHeader("Content-Type", "application/json");
                httpPost.setEntity(new StringEntity(jsonPayload, ContentType.APPLICATION_JSON));

                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    int statusCode = response.getCode();
                    
                    if (statusCode >= 200 && statusCode < 300) {
                        logger.info("LOGIN_NOTIFICATION: Notification sent successfully");
                    } else {
                        logger.error("LOGIN_NOTIFICATION: Failed. Status: " + statusCode);
                    }
                }
            } catch (Exception e) {
                logger.error("LOGIN_NOTIFICATION: Error sending notification", e);
            }
        }).start();
    }
}