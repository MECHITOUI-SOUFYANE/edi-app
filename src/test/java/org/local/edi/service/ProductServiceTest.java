package org.local.edi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.local.edi.service.edi.CsvBatchImportService;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private CsvBatchImportService csvBatchImportService;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("importCsv délègue à CsvBatchImportService et retourne le résultat")
    void importCsv_delegatesToBatchService() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile("file", "products.csv", "text/csv", "code,name\nP001,Produit 1".getBytes());
        DataImportResultDto expectedResult = DataImportResultDto.builder()
                .totalRows(1)
                .importedRows(1)
                .failedRows(0)
                .build();
        when(csvBatchImportService.importCsv(any(), any(String.class), any())).thenReturn(expectedResult);

        // Act
        DataImportResultDto result = productService.importCsv(file);

        // Assert
        assertThat(result).isEqualTo(expectedResult);
        verify(csvBatchImportService, times(1)).importCsv(eq(file), any(String.class), any());
    }

    @Test
    @DisplayName("importCsv transmet le bon SQL à CsvBatchImportService")
    void importCsv_passesCorrectSql() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile("file", "products.csv", "text/csv", "code,name\nP001,Produit 1".getBytes());
        when(csvBatchImportService.importCsv(any(), any(String.class), any())).thenReturn(DataImportResultDto.builder().build());
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        productService.importCsv(file);

        // Assert
        verify(csvBatchImportService).importCsv(eq(file), sqlCaptor.capture(), any());
        String sql = sqlCaptor.getValue();
        assertThat(sql).contains("INSERT INTO products");
        assertThat(sql).contains("code, name, description");
    }
}
