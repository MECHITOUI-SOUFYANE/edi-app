package org.local.edi.service;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DataImportResultDto {

    private int totalRows;       // number of rows found in the CSV (excluding header)
    private int importedRows;    // number of rows successfully imported
    private int failedRows;      // number of rows that failed
    private List<String> errors; // per-row error messages
}
