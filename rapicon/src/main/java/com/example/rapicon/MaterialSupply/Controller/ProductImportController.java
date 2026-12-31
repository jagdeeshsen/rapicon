package com.example.rapicon.MaterialSupply.Controller;

import com.example.rapicon.MaterialSupply.DTO.ImportResult;
import com.example.rapicon.MaterialSupply.Service.ProductImportService;
import com.example.rapicon.Security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductImportController {

    private final ProductImportService importService;

    @PostMapping(value = "/import/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResult> importProducts(@RequestPart("file") MultipartFile file, Authentication auth){
        return ResponseEntity.ok(importService.importFile(currentVendorId(auth), file));
    }

    private Long currentVendorId(Authentication auth){
        return ((UserDetailsImpl) auth.getPrincipal()).getId();
    }
}
