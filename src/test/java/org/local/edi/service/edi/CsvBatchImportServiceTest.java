package org.local.edi.service.edi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.local.edi.service.DataImportResultDto;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CsvBatchImportServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private CsvRowBinder rowBinder;

    private CsvBatchImportService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CsvBatchImportService(jdbcTemplate);
    }

    @Test
    @DisplayName("importCsv retourne une erreur si le fichier est vide")
    void importCsv_emptyFile() {
        MultipartFile file = new MockMultipartFile("file", new byte[0]);
        DataImportResultDto result = service.importCsv(file, "INSERT ...", rowBinder);
        assertThat(result.getTotalRows()).isZero();
        assertThat(result.getImportedRows()).isZero();
        assertThat(result.getFailedRows()).isZero();
        assertThat(result.getErrors()).isNotEmpty();
    }

    @Test
    @DisplayName("importCsv traite un fichier CSV valide et insère les lignes")
    void importCsv_validCsv() throws Exception {
        String csv = "col1,col2\nval1,val2\nval3,val4";
        MultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csv.getBytes());
        // Mock jdbcTemplate.execute pour simuler l'insertion
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).then(invocation -> {
            ConnectionCallback cb = invocation.getArgument(0);
            Connection mockCon = mock(Connection.class);
            PreparedStatement ps = mock(PreparedStatement.class);
            when(mockCon.prepareStatement(anyString())).thenReturn(ps);
            doNothing().when(ps).addBatch();
            when(ps.executeBatch()).thenReturn(new int[]{1, 1});
            doNothing().when(ps).close();
            return cb.doInConnection(mockCon);
        });
        doNothing().when(rowBinder).bindRow(any(), any());
        DataImportResultDto result = service.importCsv(file, "INSERT ...", rowBinder, 2);
        assertThat(result.getTotalRows()).isEqualTo(2);
        assertThat(result.getImportedRows()).isEqualTo(2);
        assertThat(result.getFailedRows()).isZero();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    @DisplayName("importCsv gère les erreurs de ligne et les stocke dans errors")
    void importCsv_rowError() throws Exception {
        String csv = "col1,col2\nval1,val2\nval3,val4";
        MultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csv.getBytes());
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).then(invocation -> {
            ConnectionCallback cb = invocation.getArgument(0);
            Connection mockCon = mock(Connection.class);
            PreparedStatement ps = mock(PreparedStatement.class);
            when(mockCon.prepareStatement(anyString())).thenReturn(ps);
            doNothing().when(ps).addBatch();
            when(ps.executeBatch()).thenReturn(new int[]{1, 1});
            doNothing().when(ps).close();
            return cb.doInConnection(mockCon);
        });
        doNothing().when(rowBinder).bindRow(any(), any());
        // Simule une exception sur la 2e ligne
        doThrow(new RuntimeException("Erreur de test")).doNothing().when(rowBinder).bindRow(any(), any());
        DataImportResultDto result = service.importCsv(file, "INSERT ...", rowBinder, 2);
        assertThat(result.getTotalRows()).isEqualTo(2);
        assertThat(result.getImportedRows()).isEqualTo(0);
        assertThat(result.getFailedRows()).isEqualTo(2);
        assertThat(result.getErrors()).isNotEmpty();
        assertThat(result.getErrors().get(0)).contains("Erreur de test");
    }

    @Test
    @DisplayName("importCsv gère une exception globale et la stocke dans errors")
    void importCsv_globalError() throws Exception {
        String csv = "col1,col2\nval1,val2";
        MultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csv.getBytes());
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).thenThrow(new RuntimeException("Global fail"));
        DataImportResultDto result = service.importCsv(file, "INSERT ...", rowBinder, 2);
        assertThat(result.getTotalRows()).isEqualTo(0);
        assertThat(result.getImportedRows()).isEqualTo(0);
        assertThat(result.getFailedRows()).isEqualTo(0);
        assertThat(result.getErrors()).isNotEmpty();
        assertThat(result.getErrors().get(0)).contains("Global error");
    }

    @Test
    @DisplayName("importCsv (overload) utilise la taille de lot par défaut")
    void importCsv_overloadUsesDefaultBatchSize() throws Exception {
        String csv = "col1,col2\nval1,val2";
        MultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csv.getBytes());
        when(jdbcTemplate.execute(any(ConnectionCallback.class))).thenReturn(null);
        doNothing().when(rowBinder).bindRow(any(), any());
        DataImportResultDto result = service.importCsv(file, "INSERT ...", rowBinder);
        assertThat(result).isNotNull();
    }
}
