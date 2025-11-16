package org.local.edi.utils;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.local.edi.enums.ProductStatus;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

public class CsvHelperUtilsTest {

    private CSVRecord record(String csvLine) throws IOException {
        CSVParser parser = CSVParser.parse(csvLine, CSVFormat.DEFAULT.withHeader(
                "code", "price", "qty", "discount", "active", "date", "status", "desc"
        ));
        return parser.getRecords().get(0);
    }

    @Test
    @DisplayName("required retourne la valeur trimée ou lève une exception si vide")
    void testRequired() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.required(r, "code")).isEqualTo("P001");
        assertThatThrownBy(() -> CsvHelperUtils.required(r, "test"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("optional retourne la valeur trimée ou null si absente ou vide")
    void testOptional() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE, ");
        assertThat(CsvHelperUtils.optional(r, "desc")).isNull();
        assertThat(CsvHelperUtils.optional(r, "code")).isEqualTo("P001");
        assertThat(CsvHelperUtils.optional(r, "notfound")).isNull();
    }

    @Test
    @DisplayName("toBigDecimal et toBigDecimalOrNull")
    void testBigDecimal() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.toBigDecimal(r, "price")).isEqualByComparingTo("10.5");
        assertThat(CsvHelperUtils.toBigDecimalOrNull(r, "discount")).isEqualByComparingTo("1.2");
        assertThat(CsvHelperUtils.toBigDecimalOrNull(r, "desc")).isNull();
    }

    @Test
    @DisplayName("toIntegerOrNull")
    void testInteger() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.toIntegerOrNull(r, "qty")).isEqualTo(5);
        assertThat(CsvHelperUtils.toIntegerOrNull(r, "desc")).isNull();
    }

    @Test
    @DisplayName("toDoubleOrNull")
    void testDouble() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.toDoubleOrNull(r, "price")).isEqualTo(10.5);
        assertThat(CsvHelperUtils.toDoubleOrNull(r, "desc")).isNull();
    }

    @Test
    @DisplayName("toBooleanOrNull")
    void testBoolean() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.toBooleanOrNull(r, "active")).isTrue();
        assertThat(CsvHelperUtils.toBooleanOrNull(r, "desc")).isFalse();
    }

    @Test
    @DisplayName("toLocalDateOrNull")
    void testLocalDate() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,ACTIVE,desc");
        assertThat(CsvHelperUtils.toLocalDateOrNull(r, "date")).isEqualTo(LocalDate.of(2023, 1, 1));
        assertThat(CsvHelperUtils.toLocalDateOrNull(r, "desc")).isNull();
    }

    @Test
    @DisplayName("toStatus retourne l'enum ou ACTIVE par défaut")
    void testToStatus() throws IOException {
        CSVRecord r = record("P001,10.5,5,1.2,true,2023-01-01,INACTIVE,desc");
        assertThat(CsvHelperUtils.toStatus(r, "status")).isEqualTo(ProductStatus.INACTIVE);
        CSVRecord r2 = record("P001,10.5,5,1.2,true,2023-01-01,,desc");
        assertThat(CsvHelperUtils.toStatus(r2, "status")).isEqualTo(ProductStatus.ACTIVE);
    }
}
