package com.ktiservice.notification_login.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.jboss.logging.Logger;

public class GeoLocationService {

    // ✅ Lire depuis les variables d'environnement
    private static final String GEOLOCATION_API_URL = System.getenv()
            .getOrDefault("GEOLOCATION_API_URL", "geo.example.com/json/");

    private static final Logger logger = Logger.getLogger(GeoLocationService.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String getLocationFromIp(String ipAddress) {
        // Vérifier si c'est une IP privée ou locale
        if (isPrivateOrLocalIp(ipAddress)) {
            logger.info("GEOLOCATION: IP is private/local (" + ipAddress + "), using automatic detection");
            // Utiliser l'API sans IP pour détecter automatiquement l'IP publique
            return getLocationAutoDetect();
        }

        // IP publique : géolocaliser normalement
        return getLocationForPublicIp(ipAddress);
    }

    /**
     * Vérifie si une IP est privée ou locale
     */
    private static boolean isPrivateOrLocalIp(String ipAddress) {
        if (ipAddress == null || ipAddress.isEmpty()) {
            return true;
        }

        // IPs locales
        if (ipAddress.equals("127.0.0.1") || 
            ipAddress.equals("0:0:0:0:0:0:0:1") ||
            ipAddress.equals("::1") ||
            ipAddress.equals("localhost")) {
            return true;
        }

        // Plages privées IPv4
        if (ipAddress.startsWith("192.168.") ||  // 192.168.0.0/16
            ipAddress.startsWith("10.") ||       // 10.0.0.0/8
            ipAddress.startsWith("172.")) {      // 172.16.0.0/12 à 172.31.0.0/12
            
            // Vérifier spécifiquement pour 172.16.x.x à 172.31.x.x
            if (ipAddress.startsWith("172.")) {
                try {
                    String[] parts = ipAddress.split("\\.");
                    int secondOctet = Integer.parseInt(parts[1]);
                    if (secondOctet >= 16 && secondOctet <= 31) {
                        return true;
                    }
                } catch (Exception e) {
                    return true; // En cas de doute, considérer comme privée
                }
            }
            return true;
        }

        return false;
    }

    /**
     * Géolocalisation automatique (sans spécifier d'IP)
     * L'API détecte automatiquement l'IP publique du serveur
     */
    private static String getLocationAutoDetect() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // URL sans IP : l'API détecte automatiquement
            HttpGet request = new HttpGet(GEOLOCATION_API_URL);
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                String jsonResponse = EntityUtils.toString(response.getEntity());
                logger.info("GEOLOCATION: Auto-detect response: " + jsonResponse);
                
                JsonNode jsonNode = objectMapper.readTree(jsonResponse);

                if (jsonNode.has("status") && "success".equals(jsonNode.get("status").asText())) {
                    String city = jsonNode.has("city") ? jsonNode.get("city").asText() : null;
                    String country = jsonNode.has("country") ? jsonNode.get("country").asText() : null;

                    if (city != null && !city.isEmpty()) {
                        logger.info("GEOLOCATION: Detected city: " + city);
                        return city;
                    } else if (country != null && !country.isEmpty()) {
                        logger.info("GEOLOCATION: Detected country: " + country);
                        return country;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("GEOLOCATION: Failed to auto-detect location", e);
        }

        return "Yaoundé"; // Valeur par défaut
    }

    /**
     * Géolocalisation pour une IP publique spécifique
     */
    private static String getLocationForPublicIp(String ipAddress) {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(GEOLOCATION_API_URL + ipAddress);
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                String jsonResponse = EntityUtils.toString(response.getEntity());
                logger.info("GEOLOCATION: Response for IP " + ipAddress + ": " + jsonResponse);
                
                JsonNode jsonNode = objectMapper.readTree(jsonResponse);

                if (jsonNode.has("status") && "success".equals(jsonNode.get("status").asText())) {
                    String city = jsonNode.has("city") ? jsonNode.get("city").asText() : null;
                    String country = jsonNode.has("country") ? jsonNode.get("country").asText() : null;

                    if (city != null && !city.isEmpty()) {
                        return city;
                    } else if (country != null && !country.isEmpty()) {
                        return country;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("GEOLOCATION: Failed to get location for IP: " + ipAddress, e);
        }

        return "Yaoundé"; // Valeur par défaut
    }
}