package org.local.edi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.local.edi.repository.ProductRepository;
import org.local.edi.service.edi.CsvBatchImportService;
import org.local.edi.service.edi.CsvRowBinder;
import org.local.edi.utils.CsvHelperUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final CsvBatchImportService csvBatchImportService;

    @Transactional
    public DataImportResultDto importCsv(MultipartFile file) {

        final String sql =
                "INSERT INTO products (" +
                        "code, name, description, base_price, " +
                        "discount_amount, discount_rate, currency, " +
                        "stock_quantity, stock_minimum, stock_maximum, " +
                        "weight, height, width, depth, " +
                        "brand, category, status, " +
                        "manufacturing_date, expiry_date, " +
                        "is_active, is_taxable, " +
                        "created_by, updated_by" +
                        ") VALUES (" +
                        "?, ?, ?, ?, ?, " +        //  1- 5
                        "?, ?, ?, ?, ?, " +        //  6-10
                        "?, ?, ?, ?, ?, " +        // 11-15
                        "?, ?, ?, ?, ?, " +        // 16-20
                        "?, ?, ?" +                // 21-23
                        ")";

        CsvRowBinder productBinder = (ps, record) -> {
            int idx = 1;

            ps.setString(idx++, CsvHelperUtils.required(record, "code"));          //  1
            ps.setString(idx++, CsvHelperUtils.required(record, "name"));          //  2
            ps.setString(idx++, CsvHelperUtils.optional(record, "description"));   //  3
            ps.setBigDecimal(idx++, CsvHelperUtils.toBigDecimal(record, "basePrice")); //  4
            ps.setBigDecimal(idx++, CsvHelperUtils.toBigDecimalOrNull(record, "discountAmount")); //  5

            ps.setBigDecimal(idx++, CsvHelperUtils.toBigDecimalOrNull(record, "discountRate"));   //  6
            ps.setString(idx++, CsvHelperUtils.optional(record, "currency"));                      //  7
            ps.setObject(idx++, CsvHelperUtils.toIntegerOrNull(record, "stockQuantity"));          //  8
            ps.setObject(idx++, CsvHelperUtils.toIntegerOrNull(record, "stockMinimum"));           //  9
            ps.setObject(idx++, CsvHelperUtils.toIntegerOrNull(record, "stockMaximum"));           // 10

            ps.setObject(idx++, CsvHelperUtils.toDoubleOrNull(record, "weight"));  // 11
            ps.setObject(idx++, CsvHelperUtils.toDoubleOrNull(record, "height"));  // 12
            ps.setObject(idx++, CsvHelperUtils.toDoubleOrNull(record, "width"));   // 13
            ps.setObject(idx++, CsvHelperUtils.toDoubleOrNull(record, "depth"));   // 14

            ps.setString(idx++, CsvHelperUtils.optional(record, "brand"));         // 15
            ps.setString(idx++, CsvHelperUtils.optional(record, "category"));      // 16
            ps.setString(idx++, CsvHelperUtils.toStatus(record, "status").name()); // 17

            ps.setObject(idx++, CsvHelperUtils.toLocalDateOrNull(record, "manufacturingDate")); // 18
            ps.setObject(idx++, CsvHelperUtils.toLocalDateOrNull(record, "expiryDate"));        // 19

            ps.setObject(idx++, CsvHelperUtils.toBooleanOrNull(record, "isActive"));  // 20
            ps.setObject(idx++, CsvHelperUtils.toBooleanOrNull(record, "isTaxable")); // 21

            ps.setString(idx++, CsvHelperUtils.optional(record, "createdBy")); // 22
            ps.setString(idx++, CsvHelperUtils.optional(record, "updatedBy")); // 23
        };

        // Delegates to generic importer (keeps @Transactional on the facade)
        return csvBatchImportService.importCsv(file, sql, productBinder);
    }
}
