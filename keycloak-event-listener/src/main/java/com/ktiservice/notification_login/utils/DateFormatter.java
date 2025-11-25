package com.ktiservice.notification_login.utils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateFormatter {

    /**
     * Formate une date ISO 8601 en format français lisible
     * 
     * @param isoDateTime Date au format ISO 8601 (ex: 2025-11-22T10:51:03.294Z)
     * @return Date formatée (ex: Lundi le 22 Novembre 2025 à 10h51)
     */
    public static String formatToFrenchDateTime(String isoDateTime) {
        try {
            // Parser la date ISO
            Instant instant = Instant.parse(isoDateTime);
            
            // Convertir en ZonedDateTime avec le fuseau horaire de Douala
            ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Africa/Douala"));
            
            // Jour de la semaine en français
            DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEEE", Locale.FRENCH);
            String day = zonedDateTime.format(dayFormatter);
            day = capitalizeFirstLetter(day);
            
            // Date complète
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);
            String date = zonedDateTime.format(dateFormatter);
            
            // Heure
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH'h'mm");
            String time = zonedDateTime.format(timeFormatter);
            
            // Construire le résultat final
            return String.format("%s le %s à %s", day, date, time);
            
        } catch (Exception e) {
            // En cas d'erreur, retourner la date originale
            return isoDateTime;
        }
    }

    /**
     * Formate une date à partir d'un timestamp (millisecondes)
     * 
     * @param timestamp Timestamp en millisecondes
     * @return Date formatée (ex: Vendredi le 22 Novembre 2025 à 15h30)
     */
    public static String formatFromTimestamp(long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        String isoDateTime = instant.toString();
        return formatToFrenchDateTime(isoDateTime);
    }

    /**
     * Met en majuscule la première lettre d'une chaîne
     */
    private static String capitalizeFirstLetter(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    /**
     * Formate uniquement la date (sans l'heure)
     * 
     * @param isoDateTime Date au format ISO 8601
     * @return Date formatée (ex: Lundi le 22 Novembre 2025)
     */
    public static String formatToFrenchDate(String isoDateTime) {
        try {
            Instant instant = Instant.parse(isoDateTime);
            ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Africa/Douala"));
            
            DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEEE", Locale.FRENCH);
            String day = zonedDateTime.format(dayFormatter);
            day = capitalizeFirstLetter(day);
            
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH);
            String date = zonedDateTime.format(dateFormatter);
            
            return String.format("%s le %s", day, date);
            
        } catch (Exception e) {
            return isoDateTime;
        }
    }

    /**
     * Formate uniquement l'heure
     * 
     * @param isoDateTime Date au format ISO 8601
     * @return Heure formatée (ex: 15h30)
     */
    public static String formatToFrenchTime(String isoDateTime) {
        try {
            Instant instant = Instant.parse(isoDateTime);
            ZonedDateTime zonedDateTime = instant.atZone(ZoneId.of("Africa/Douala"));
            
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH'h'mm");
            return zonedDateTime.format(timeFormatter);
            
        } catch (Exception e) {
            return isoDateTime;
        }
    }
}