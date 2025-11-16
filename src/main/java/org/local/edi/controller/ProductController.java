package org.local.edi.controller;

import lombok.RequiredArgsConstructor;
import org.local.edi.service.DataImportResultDto;
import org.local.edi.service.ProductService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;


    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DataImportResultDto> importProducts(
            @RequestParam("file") MultipartFile file
    ) {
        DataImportResultDto result = productService.importCsv(file);
        return ResponseEntity.ok(result);
    }
}
