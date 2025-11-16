package org.local.edi.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVRecord;
import org.local.edi.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
public final class CsvHelperUtils {

    private CsvHelperUtils() {
        // utility class, prevent instantiation
    }

    // ---------- REQUIRED STRING ----------
    public static String required(CSVRecord r, String header) {
        String v = r.get(header);
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("Column '" + header + "' is required");
        }
        return v.trim();
    }

    // ---------- OPTIONAL STRING ----------
    public static String optional(CSVRecord r, String header) {
        if (!r.isMapped(header)) return null;
        String v = r.get(header);
        return (v == null || v.isBlank()) ? null : v.trim();
    }

    // ---------- BIG DECIMAL ----------
    public static BigDecimal toBigDecimal(CSVRecord r, String header) {
        try {
            return new BigDecimal(required(r, header));
        } catch (Exception e) {
            log.error("Erreur de parsing BigDecimal pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    public static BigDecimal toBigDecimalOrNull(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return null;
        try {
            return new BigDecimal(v);
        } catch (Exception e) {
            log.error("Erreur de parsing BigDecimal (nullable) pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    // ---------- INTEGER ----------
    public static Integer toIntegerOrNull(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return null;
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            log.error("Erreur de parsing Integer pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    // ---------- DOUBLE ----------
    public static Double toDoubleOrNull(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return null;
        try {
            return Double.parseDouble(v);
        } catch (Exception e) {
            log.error("Erreur de parsing Double pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    // ---------- BOOLEAN ----------
    public static Boolean toBooleanOrNull(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return null;
        try {
            return Boolean.parseBoolean(v);
        } catch (Exception e) {
            log.error("Erreur de parsing Boolean pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    // ---------- LOCAL DATE ----------
    public static LocalDate toLocalDateOrNull(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return null;
        try {
            return LocalDate.parse(v); // Format: yyyy-MM-dd
        } catch (Exception e) {
            log.error("Erreur de parsing LocalDate pour la colonne '{}': {}", header, e.getMessage());
            return null;
        }
    }

    // ---------- ENUM ----------
    public static ProductStatus toStatus(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return ProductStatus.ACTIVE;
        return ProductStatus.valueOf(v.toUpperCase());
    }
}
