package com.ktiservice.notification_login.utils;

import ua_parser.Parser;
import ua_parser.Client;
import org.jboss.logging.Logger;

public class DeviceDetector {

    private static final Logger logger = Logger.getLogger(DeviceDetector.class);
    private static final Parser uaParser;

    static {
        try {
            uaParser = new Parser();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize UA Parser", e);
        }
    }

    public static String detectDevice(String userAgentString) {
        if (userAgentString == null || userAgentString.isEmpty()) {
            logger.warn("DEVICE_DETECTOR: User-Agent is null or empty");
            return "Unknown Device";
        }

        try {
            // Parser le User-Agent
            Client client = uaParser.parse(userAgentString);
            
            String osFamily = client.os.family;
            String osVersion = getOsVersion(client);
            String browserName = client.userAgent.family;
            String browserVersion = getBrowserVersion(client);
            
            logger.info("DEVICE_DETECTOR: OS Family: " + osFamily);
            logger.info("DEVICE_DETECTOR: OS Version: " + osVersion);
            logger.info("DEVICE_DETECTOR: Browser: " + browserName);
            logger.info("DEVICE_DETECTOR: Browser Version: " + browserVersion);
            logger.info("DEVICE_DETECTOR: Device: " + client.device.family);

            // Détecter le type d'appareil
            return buildDeviceString(osFamily, osVersion, browserName, browserVersion, userAgentString, client);

        } catch (Exception e) {
            logger.error("DEVICE_DETECTOR: Error parsing User-Agent", e);
            return "Unknown Device";
        }
    }

    private static String buildDeviceString(String osFamily, String osVersion, 
                                           String browserName, String browserVersion,
                                           String userAgentString, Client client) {
        
        // iOS (iPhone, iPad)
        if ("iOS".equals(osFamily)) {
            if (userAgentString.toLowerCase().contains("iphone")) {
                return String.format("iPhone (iOS %s - %s %s)", osVersion, browserName, browserVersion);
            }
            if (userAgentString.toLowerCase().contains("ipad")) {
                return String.format("iPad (iOS %s - %s %s)", osVersion, browserName, browserVersion);
            }
            return String.format("iOS Device (%s %s)", browserName, browserVersion);
        }

        // Android
        if ("Android".equals(osFamily)) {
            String deviceBrand = detectAndroidBrand(userAgentString, client);
            return String.format("%s (Android %s - %s %s)", deviceBrand, osVersion, browserName, browserVersion);
        }

        // Windows
        if ("Windows".equals(osFamily)) {
            String windowsVersion = detectWindowsVersion(osVersion, userAgentString);
            return String.format("Windows %s (%s %s)", windowsVersion, browserName, browserVersion);
        }

        // macOS
        if ("Mac OS X".equals(osFamily)) {
            return String.format("MacBook (macOS %s - %s %s)", osVersion, browserName, browserVersion);
        }

        // Linux
        if ("Linux".equals(osFamily)) {
            return String.format("Linux PC (%s %s)", browserName, browserVersion);
        }

        // Chrome OS
        if ("Chrome OS".equals(osFamily)) {
            return String.format("Chromebook (%s %s)", browserName, browserVersion);
        }

        // Fallback
        return String.format("%s (%s %s)", osFamily, browserName, browserVersion);
    }

    /**
     * Détecte la version de Windows (distingue Windows 10 et 11)
     */
    private static String detectWindowsVersion(String osVersion, String userAgentString) {
        // Windows 11 a le même User-Agent que Windows 10 (NT 10.0)
        // Mais on peut utiliser des heuristiques basées sur la version du navigateur
        // ou accepter qu'on ne peut pas distinguer de manière fiable
        
        if (osVersion != null && osVersion.startsWith("10")) {
            // Note: Impossible de distinguer Windows 10 et 11 via User-Agent uniquement
            // Les deux utilisent "Windows NT 10.0"
            return "10/11"; // Indication honnête
        }
        
        if (osVersion != null && osVersion.startsWith("8")) {
            return "8";
        }
        
        if (osVersion != null && osVersion.startsWith("7")) {
            return "7";
        }
        
        return osVersion != null ? osVersion : "Unknown";
    }

    /**
     * Détecte la marque d'un appareil Android
     */
    private static String detectAndroidBrand(String userAgentString, Client client) {
        String lower = userAgentString.toLowerCase();
        
        // Le device.family peut contenir la marque
        if (client.device != null && client.device.family != null && 
            !client.device.family.equals("Other") && 
            !client.device.family.equals("Generic Smartphone")) {
            return client.device.family;
        }

        // Samsung
        if (lower.contains("samsung") || lower.contains("sm-")) {
            if (lower.contains("galaxy s24")) return "Samsung Galaxy S24";
            if (lower.contains("galaxy s23")) return "Samsung Galaxy S23";
            if (lower.contains("galaxy s22")) return "Samsung Galaxy S22";
            if (lower.contains("galaxy")) return "Samsung Galaxy";
            return "Samsung";
        }

        // Google Pixel
        if (lower.contains("pixel")) {
            if (lower.contains("pixel 9")) return "Google Pixel 9";
            if (lower.contains("pixel 8")) return "Google Pixel 8";
            if (lower.contains("pixel 7")) return "Google Pixel 7";
            return "Google Pixel";
        }

        // Xiaomi / Redmi
        if (lower.contains("xiaomi") || lower.contains("redmi") || lower.contains("mi ")) {
            if (lower.contains("redmi")) return "Xiaomi Redmi";
            return "Xiaomi";
        }

        // Huawei
        if (lower.contains("huawei")) {
            return "Huawei";
        }

        // OnePlus
        if (lower.contains("oneplus")) {
            return "OnePlus";
        }

        // Oppo
        if (lower.contains("oppo")) {
            return "Oppo";
        }

        // Vivo
        if (lower.contains("vivo")) {
            return "Vivo";
        }

        // Realme
        if (lower.contains("realme")) {
            return "Realme";
        }

        return "Android";
    }

    /**
     * Récupère la version de l'OS
     */
    private static String getOsVersion(Client client) {
        if (client.os.major == null) {
            return "Unknown";
        }
        
        StringBuilder version = new StringBuilder(client.os.major);
        
        if (client.os.minor != null) {
            version.append(".").append(client.os.minor);
        }
        
        if (client.os.patch != null) {
            version.append(".").append(client.os.patch);
        }
        
        return version.toString();
    }

    /**
     * Récupère la version du navigateur
     */
    private static String getBrowserVersion(Client client) {
        if (client.userAgent.major == null) {
            return "Unknown";
        }
        
        StringBuilder version = new StringBuilder(client.userAgent.major);
        
        if (client.userAgent.minor != null) {
            version.append(".").append(client.userAgent.minor);
        }
        
        return version.toString();
    }
}