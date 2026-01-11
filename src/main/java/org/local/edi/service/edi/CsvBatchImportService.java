package org.local.edi.service.edi;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.local.edi.service.DataImportResultDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class CsvBatchImportService {

    private static final int DEFAULT_BATCH_SIZE = 6500;
    private static final int MAX_ERRORS_STORED = 500;

    private final JdbcTemplate jdbcTemplate;

    /**
     * Generic CSV → JDBC bulk import.
     *
     * @param file      CSV file (with header)
     * @param sql       INSERT SQL with ? placeholders
     * @param rowBinder strategy to bind a CSVRecord to PreparedStatement parameters
     * @param batchSize batch size for executeBatch()
     */
    public DataImportResultDto importCsv(
            MultipartFile file,
            String sql,
            CsvRowBinder rowBinder,
            int batchSize
    ) {
        if (file == null || file.isEmpty()) {
            return DataImportResultDto.builder()
                    .totalRows(0)
                    .importedRows(0)
                    .failedRows(0)
                    .errors(List.of("Uploaded file is empty"))
                    .build();
        }

        final int[] totalRows = {0};
        final AtomicInteger[] importedRows = {new AtomicInteger()};
        final int[] batchCount = {0};
        List<String> errors = new ArrayList<>();

        long start = System.currentTimeMillis();

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
                );
                CSVParser csvParser = CSVFormat.DEFAULT
                        .builder()
                        .setHeader()             // first row = header
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .setDelimiter(';')       // use semicolon-delimited CSV (matches provided file)
                        .build()
                        .parse(reader)
        ) {
            Iterator<CSVRecord> it = csvParser.iterator();

            jdbcTemplate.execute((Connection con) -> {
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    while (it.hasNext()) {
                        CSVRecord record = it.next();
                        totalRows[0]++;
                        long rowNumber = record.getRecordNumber();

                        try {
                            // delegate mapping logic per-entity
                            rowBinder.bindRow(ps, record);

                            ps.addBatch();
                            batchCount[0]++;
                            importedRows[0].getAndIncrement();

                            if (batchCount[0] % batchSize == 0) {
                                ps.executeBatch();
                            }

                        } catch (Exception rowEx) {
                            importedRows[0].getAndDecrement(); // this row failed
                            if (errors.size() < MAX_ERRORS_STORED) {
                                errors.add("Row " + rowNumber + ": " + rowEx.getMessage());
                            }
                        }
                    }

                    if (batchCount[0] % batchSize != 0) {
                        ps.executeBatch();
                    }
                }
                return null;
            });

        } catch (Exception e) {
            log.error("Error during CSV bulk import", e);
            errors.add("Global error: " + e.getMessage());
        }

        long elapsedMs = System.currentTimeMillis() - start;
        int failedRows = totalRows[0] - importedRows[0].get();

        log.info("Bulk import done: {} rows (failed: {}) in {} ms", importedRows[0], failedRows, elapsedMs);

        return DataImportResultDto.builder()
                .totalRows(totalRows[0])
                .importedRows(importedRows[0].get())
                .failedRows(failedRows)
                .errors(errors)
                .build();
    }

    /**
     * Convenience overload using default batch size.
     */
    public DataImportResultDto importCsv(
            MultipartFile file,
            String sql,
            CsvRowBinder rowBinder
    ) {
        return importCsv(file, sql, rowBinder, DEFAULT_BATCH_SIZE);
    }
}
