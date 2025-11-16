package org.local.edi.service.edi;

import org.apache.commons.csv.CSVRecord;

import java.sql.PreparedStatement;

@FunctionalInterface
public interface CsvRowBinder {
    void bindRow(PreparedStatement ps, CSVRecord record) throws Exception;
}
