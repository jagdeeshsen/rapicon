package com.example.rapicon.MaterialSupply.Controller;

import com.example.rapicon.MaterialSupply.DTO.*;
import com.example.rapicon.MaterialSupply.Entity.MaterialProduct;
import com.example.rapicon.MaterialSupply.Service.ProductService;
import com.example.rapicon.Security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class MaterialProductController {

    private final ProductService service;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createProduct(@Valid @RequestPart("product") ProductRequest request,
                                           @RequestPart(value = "image", required = false)MultipartFile image,
                                           Authentication authentication){
        try{
            Long id = ((UserDetailsImpl) authentication.getPrincipal()).getId();
            service.createProduct(id, request, image);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Product created successfully"));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @PutMapping("/update/{id}")
    private ResponseEntity<ProductResponse> updateProduct(@PathVariable("id") Long id,
                                                          @RequestPart("product") ProductUpdateRequest request,
                                                          @RequestPart(value = "image", required = false) MultipartFile image){
        try{
            return ResponseEntity.ok(service.updateProduct(id, request, image));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @PatchMapping("/update/{id}/stock")
    public ResponseEntity<ProductStockUpdateResponse> updateProductStock(@PathVariable("id") Long id,
                                                                         @RequestParam("stock")BigDecimal stock){
        try {
            return ResponseEntity.ok(service.updateProductStock(id, stock));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @PatchMapping("/update/{id}/price")
    public ResponseEntity<ProductPriceUpdateResponse> updateProductPrice(@PathVariable("id") Long id,
                                                                         @RequestParam("price") BigDecimal price){
        try {
            return ResponseEntity.ok(service.updateProductPrice(id, price));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable("id") Long id){
        try {
            MaterialProduct product = service.getProductById(id);
            return ResponseEntity.ok(service.convertToProductResponse(product));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/products")
    public ResponseEntity<Page<MaterialProduct>> getProducts(@RequestParam(value = "page") int page, @RequestParam(value = "size") int size){
        try {
            return ResponseEntity.ok(service.getProducts(page, size));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/vendor/products")
    public ResponseEntity<Page<MaterialProduct>> getVendorProducts(@RequestParam(value = "page") int page, @RequestParam(value = "size") int size, Authentication authentication){
        try {
            Long id = ((UserDetailsImpl) authentication.getPrincipal()).getId();
            return ResponseEntity.ok(service.getVendorProducts(id, page, size));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/deactivate/{id}")
    public ResponseEntity<?> deactivateProduct(@PathVariable("id") Long id){
        try{
            service.deactivateProduct(id);
            return ResponseEntity.ok("Product is deactivate successfully");
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
