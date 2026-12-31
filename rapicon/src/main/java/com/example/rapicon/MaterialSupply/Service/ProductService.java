package com.example.rapicon.MaterialSupply.Service;

import com.example.rapicon.DTO.StatusUpdateRequest;
import com.example.rapicon.Enum.Status;
import com.example.rapicon.MaterialSupply.DTO.*;
import com.example.rapicon.MaterialSupply.Entity.Category;
import com.example.rapicon.MaterialSupply.Entity.MaterialProduct;
import com.example.rapicon.MaterialSupply.Entity.MaterialVendor;
import com.example.rapicon.MaterialSupply.Repository.CategoryRepo;
import com.example.rapicon.MaterialSupply.Repository.ProductRepo;
import com.example.rapicon.Service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo materialProductRepo;
    private final CategoryRepo categoryRepo;
    private final S3Service s3Service;
    private final MaterialVendorService vendorService;
    private final ProductSkuService skuService;

    @Transactional
    public void createProduct(Long id, ProductRequest request, MultipartFile image){
        try{
            MaterialVendor vendor = vendorService.getVendorById(id);
            MaterialProduct product = new MaterialProduct();

            Category ctg = categoryRepo.findByName(request.getCategory());

            if(ctg == null){
                throw new RuntimeException(request.getCategory() + "is not present in category list");
            }
            String sku = skuService.generateSku(ctg.getCategoryCode());

            product.setName(request.getName());
            product.setBrand(request.getBrand());
            product.setVendor(vendor);
            product.setCategory(ctg);
            product.setSku(sku);
            product.setDescription(request.getDescription());
            product.setUnit(request.getUnit());

            product.setPrice(request.getPrice());
            product.setGstRate(request.getGstRate());
            product.setHsnCode(request.getHsnCode());
            product.setStockQty(request.getStockQty());
            product.setMinOrderQty(request.getMinOrderQty());
            product.setSpecifications(request.getSpecifications());

            // Upload image to s3
            if(image != null && !image.isEmpty()){
                String url = s3Service.uploadMaterialProducts(image, "construction-material-products");
                product.setImageUrl(url);
            }

            product.setCreatedAt(Instant.now());

            materialProductRepo.save(product);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public MaterialProduct getProductById(Long id){
        return materialProductRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: "+ id));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request, MultipartFile image) throws IOException {

        MaterialProduct product = getProductById(id);

        Category ctg = categoryRepo.findByName(request.getCategory());

        if(ctg == null){
            throw new RuntimeException(request.getCategory() + "is not present in category list");
        }

        product.setName(request.getName());
        product.setUnit(request.getUnit());
        product.setBrand(request.getBrand());
        product.setCategory(ctg);

        if(request.getSku() != null){
            product.setSku(request.getSku());
        }

        if(request.getHsnCode() != null){
            product.setHsnCode(request.getHsnCode());
        }

        if(request.getGstRate() != null){
            product.setGstRate(request.getGstRate());
        }

        if( request.getMinOrderQty() != null){
            product.setMinOrderQty(request.getMinOrderQty());
        }

        if(request.getSpecifications() != null){
            product.setSpecifications(request.getSpecifications());
        }

        if(image != null && !image.isEmpty()){
            String url = s3Service.uploadMaterialProducts(image, "construction-material-products");
        }

        if(request.getDescription() != null){
            product.setDescription(request.getDescription());
        }

        product.setStatus(Status.PENDING);
        product.setUpdatedAt(Instant.now());
        return convertToProductResponse(materialProductRepo.save(product));
    }

    @Transactional
    public ProductStockUpdateResponse updateProductStock(Long id, BigDecimal stock){
        MaterialProduct product  = getProductById(id);

        if(stock != null && stock.compareTo(BigDecimal.ZERO) >= 0){
            product.setStockQty(stock);
        }
        product.setUpdatedAt(Instant.now());
        MaterialProduct pdt = materialProductRepo.save(product);
        return new ProductStockUpdateResponse(pdt.getProductId(), pdt.getName(), pdt.getStockQty());
    }

    @Transactional
    public ProductPriceUpdateResponse updateProductPrice(Long id, BigDecimal price){
        MaterialProduct product = getProductById(id);
        BigDecimal previousPrice = product.getPrice();

        if(price != null && price.compareTo(BigDecimal.ONE) >= 0){
            product.setPrice(price);
        }
        product.setUpdatedAt(Instant.now());
        MaterialProduct pdt = materialProductRepo.save(product);
        return new ProductPriceUpdateResponse(pdt.getProductId(), pdt.getName(), pdt.getPrice(), previousPrice);
    }

    public Page<MaterialProduct> getProductByCategory(Long categoryId, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return materialProductRepo.findByCategoryId(categoryId, pageable);
    }

    @Transactional
    public ProductResponse updateProductStatus(Long id, StatusUpdateRequest request){
        MaterialProduct product = getProductById(id);

        product.setStatus(request.getStatus());
        product.setUpdatedAt(Instant.now());

        MaterialProduct pdt = materialProductRepo.save(product);
        return convertToProductResponse(pdt);
    }

    public Page<MaterialProduct> getApprovedProducts(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return materialProductRepo.findByStatus(Status.APPROVED, pageable);
    }

    public Page<MaterialProduct> getProducts(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return materialProductRepo.findAll(pageable);
    }

    public Page<MaterialProduct> getVendorProducts(Long vendorId, int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return materialProductRepo.findByVendorId(vendorId, pageable);
    }

    public void deactivateProduct(Long id){
        MaterialProduct product = getProductById(id);

        product.setStatus(Status.DEACTIVATE);
        product.setUpdatedAt(Instant.now());

        materialProductRepo.save(product);
    }

    public ProductResponse convertToProductResponse(MaterialProduct product){
        ProductResponse response = new ProductResponse();

        response.setProductId(product.getProductId());
        response.setCategory(product.getCategory());
        response.setName(product.getName());
        response.setSku(product.getSku());
        response.setBrand(product.getBrand());
        response.setDescription(product.getDescription());
        response.setUnit(product.getUnit());
        response.setPrice(product.getPrice());
        response.setGstRate(product.getGstRate());
        response.setHsnCode(product.getHsnCode());
        response.setStockQty(product.getStockQty());
        response.setMinOrderQty(product.getMinOrderQty());
        response.setSpecifications(product.getSpecifications());
        response.setImageUrl(product.getImageUrl());

        return response;
    }
}
