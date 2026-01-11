package org.local.edi.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVRecord;
import org.local.edi.enums.ProductStatus;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

@Slf4j
public final class CsvHelperUtils {

    private CsvHelperUtils() {
        // utility class, prevent instantiation
    }

    private static String normalizeHeader(String h) {
        if (h == null) return null;
        String s = h.trim().toLowerCase();
        // remove BOM and invisible characters
        s = s.replace("\uFEFF", "").replace("\u200B", "");
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", ""); // remove accents
        s = s.replaceAll("[^a-z0-9]", ""); // remove non-alphanumeric
        return s;
    }

    private static String findHeaderKey(CSVRecord r, String header) {
        try {
            Map<String, String> map = r.toMap();
            if (map.containsKey(header)) return header;
            String target = normalizeHeader(header);
            for (String k : map.keySet()) {
                if (normalizeHeader(k).equals(target)) return k;
            }
        } catch (Exception e) {
            // fallback
        }
        return null;
    }

    // ---------- REQUIRED STRING ----------
    public static String required(CSVRecord r, String header) {
        String key = findHeaderKey(r, header);
        String v = null;
        if (key != null) v = r.get(key);
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException("Column '" + header + "' is required");
        }
        return v.trim();
    }

    // ---------- OPTIONAL STRING ----------
    public static String optional(CSVRecord r, String header) {
        String key = findHeaderKey(r, header);
        if (key == null) return null;
        String v = r.get(key);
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
        v = v.trim();
        // try dd/MM/yyyy first (sample), then ISO yyyy-MM-dd
        DateTimeFormatter dmy = DateTimeFormatter.ofPattern("d/MM/yyyy");
        try {
            return LocalDate.parse(v, dmy);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(v); // ISO
            } catch (DateTimeParseException ex) {
                log.error("Erreur de parsing LocalDate pour la colonne '{}': {}", header, ex.getMessage());
                return null;
            }
        }
    }

    // ---------- ENUM ----------
    public static ProductStatus toStatus(CSVRecord r, String header) {
        String v = optional(r, header);
        if (v == null) return ProductStatus.ACTIVE;
        return ProductStatus.valueOf(v.toUpperCase());
    }
}
