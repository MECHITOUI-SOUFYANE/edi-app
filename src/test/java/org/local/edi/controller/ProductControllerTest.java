package org.local.edi.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.local.edi.service.DataImportResultDto;
import org.local.edi.service.ProductService;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("POST /api/products/import - succès")
    void importProducts_success() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "file", "products.csv", "text/csv", "code,name\nP001,Produit 1".getBytes()
        );
        DataImportResultDto resultDto = DataImportResultDto.builder()
                .importedRows(1)
                .failedRows(0)
                .totalRows(1)
                .build();
        Mockito.when(productService.importCsv(any())).thenReturn(resultDto);

        // Act & Assert
        mockMvc.perform(multipart("/api/products/import")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedRows").value(1))
                .andExpect(jsonPath("$.failedRows").value(0))
                .andExpect(jsonPath("$.totalRows").value(1));
    }

    @Test
    @DisplayName("POST /api/products/import - erreur de service")
    void importProducts_serviceError() throws Exception {
        // Arrange
        MockMultipartFile file = new MockMultipartFile(
                "file", "products.csv", "text/csv", "code,name\nP001,Produit 1".getBytes()
        );
        Mockito.when(productService.importCsv(any())).thenThrow(new RuntimeException("Erreur d'import"));

        // Act & Assert
        mockMvc.perform(multipart("/api/products/import")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().is5xxServerError());
    }
}
