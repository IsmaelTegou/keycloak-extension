package com.ktiservice.notification_login.utils;

import ua_parser.Parser;
import ua_parser.Client;
import org.jboss.logging.Logger;

public class PlatformDetector {

    private static final Logger logger = Logger.getLogger(PlatformDetector.class);
    private static final Parser uaParser;

    static {
        try {
            uaParser = new Parser();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize UA Parser", e);
        }
    }

    public static String detectPlatform(String userAgentString) {
        if (userAgentString == null || userAgentString.isEmpty()) {
            return "WEB";
        }

        try {
            Client client = uaParser.parse(userAgentString);
            String osFamily = client.os.family;

            // iOS
            if ("iOS".equals(osFamily)) {
                return "IOS";
            }

            // Android
            if ("Android".equals(osFamily)) {
                return "ANDROID";
            }

            // Web (par défaut)
            return "WEB";

        } catch (Exception e) {
            logger.error("PLATFORM_DETECTOR: Error detecting platform", e);
            return "WEB";
        }
    }

    public static String detectOsVersion(String userAgentString) {
        if (userAgentString == null || userAgentString.isEmpty()) {
            return "Unknown";
        }

        try {
            Client client = uaParser.parse(userAgentString);
            
            if (client.os.major == null) {
                return "Unknown";
            }
            
            StringBuilder version = new StringBuilder(client.os.family);
            version.append(" ").append(client.os.major);
            
            if (client.os.minor != null) {
                version.append(".").append(client.os.minor);
            }
            
            if (client.os.patch != null) {
                version.append(".").append(client.os.patch);
            }
            
            return version.toString();

        } catch (Exception e) {
            logger.error("PLATFORM_DETECTOR: Error detecting OS version", e);
            return "Unknown";
        }
    }
}