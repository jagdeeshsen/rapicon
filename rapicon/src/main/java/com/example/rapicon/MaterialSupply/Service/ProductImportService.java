package com.example.rapicon.MaterialSupply.Service;

import com.example.rapicon.Enum.Status;
import com.example.rapicon.MaterialSupply.DTO.ByteArrayMultipartFile;
import com.example.rapicon.MaterialSupply.DTO.ImportResult;
import com.example.rapicon.MaterialSupply.Entity.Category;
import com.example.rapicon.MaterialSupply.Entity.MaterialProduct;
import com.example.rapicon.MaterialSupply.Entity.MaterialVendor;
import com.example.rapicon.MaterialSupply.Entity.SheetReader;
import com.example.rapicon.MaterialSupply.Repository.CategoryRepo;
import com.example.rapicon.MaterialSupply.Repository.ProductRepo;
import com.example.rapicon.Service.S3Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductImportService {
    private static final List<String> REQUIRED =
            List.of("category", "name", "brand", "description", "unit", "price");

    private final MaterialVendorService vendorService;
    private final CategoryRepo categoryRepo;
    private final ProductRepo productRepo;
    private final ProductSkuService skuService;
    private final S3Service s3Service;
    private final ObjectMapper json;

    // Deliberately not @Transactional: each good row is saved even if another row fails.
    public ImportResult importFile(Long vendorId, MultipartFile file) {
        SheetReader.Table table;
        MaterialVendor vendor = vendorService.getVendorById(vendorId);
        try {
            table = SheetReader.read(file);
        } catch (IllegalArgumentException e) {
            return fileError(e.getMessage());
        } catch (IOException | RuntimeException e) {
            return fileError("The file could not be read. Use the template and try again.");
        }

        List<String> missing = REQUIRED.stream()
                .filter(c -> !table.headers().contains(c.toLowerCase(Locale.ROOT))).toList();
        if (!missing.isEmpty()) return fileError("Missing columns: " + String.join(", ", missing));
        if (table.rows().isEmpty()) return fileError("The file has no product rows.");

        List<ImportResult.RowError> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int imported = 0;
        for (SheetReader.Row row : table.rows()) {
            String sku = "";
            try {
                Category ctg = categoryRepo.findByNameIgnoreCase(row.get("category"))
                        .orElseThrow(() -> new IllegalArgumentException("Unknown category: " + row.get("category")));
                sku = skuService.generateSku(ctg.getCategoryCode());

                MaterialProduct product = toProduct(vendor, ctg, sku, row);
                if (productRepo.existsBySkuIgnoreCase(sku)) throw new IllegalArgumentException("SKU already exists.");

                if (row.image() != null) {
                    product.setImageUrl(s3Service.uploadMaterialProducts(toMultipart(row.image(), sku), "construction-material-products"));
                }
                productRepo.saveAndFlush(product);
                imported++;
            } catch (IllegalArgumentException e) {
                errors.add(new ImportResult.RowError(row.number(), sku, e.getMessage()));
            } catch (DataIntegrityViolationException e) {
                errors.add(new ImportResult.RowError(row.number(), sku, "The database rejected this row."));
            } catch (IOException e) {
                errors.add(new ImportResult.RowError(row.number(), sku, "Image upload failed."));
            } catch (RuntimeException e) {
                errors.add(new ImportResult.RowError(row.number(), sku, "This row could not be imported."));
            }
        }
        return new ImportResult(table.rows().size(), imported, errors.size(), errors);
    }

    private static ImportResult fileError(String message) {
        return new ImportResult(0, 0, 0, List.of(new ImportResult.RowError(1, "", message)));
    }

    private MaterialProduct toProduct(MaterialVendor vendor, Category ctg, String sku, SheetReader.Row row) {
        for (String column : REQUIRED)
            if (row.get(column).isBlank()) throw new IllegalArgumentException(column + " is required.");

        MaterialProduct p = new MaterialProduct();

        p.setVendor(vendor);
        p.setCategory(ctg);
        p.setSku(sku);

        p.setName(limit(row, "name", 255));
        p.setBrand(limit(row, "brand", 255));
        p.setDescription(limit(row, "description", 255));
        p.setUnit(limit(row, "unit", 255));
        p.setHsnCode(limit(row, "hsnCode", 255));

        BigDecimal price = number(row, "price", "9999999999.99");
        if (price.signum() <= 0) throw new IllegalArgumentException("price must be greater than zero.");
        p.setPrice(price);
        p.setGstRate(number(row, "gstRate", "100"));

        // Blank cells keep the defaults declared in the entity (stock 0, step 1, minimum 1).
        BigDecimal stock = number(row, "stockQty", "999999999.999");
        if (stock != null) p.setStockQty(stock);
        BigDecimal step = positive(row, "qtyStep");
        if (step != null) p.setQtyStep(step);
        BigDecimal minimum = positive(row, "minOrderQty");
        if (minimum != null) p.setMinOrderQty(minimum);
        Map<String, Object> specifications = specifications(row.get("specifications"));
        if (specifications != null) p.setSpecifications(specifications);

        String url = limit(row, "image", 255);
        if (!url.isEmpty() && !url.startsWith("https://")) throw new IllegalArgumentException("image must be a picture or an https:// link.");
        p.setImageUrl(url.isEmpty() ? null : url);

        p.setStatus(Status.PENDING);
        p.setCreatedAt(Instant.now());
        p.setUpdatedAt(Instant.now());
        return p; // productId and version stay null so JPA inserts a new row
    }

    private static BigDecimal positive(SheetReader.Row row, String column) {
        BigDecimal value = number(row, column, "999999999.999");
        if (value != null && value.signum() == 0) throw new IllegalArgumentException(column + " must be greater than zero.");
        return value;
    }

    private static String limit(SheetReader.Row row, String column, int max) {
        String value = row.get(column);
        if (value.length() > max) throw new IllegalArgumentException(column + " is longer than " + max + " characters.");
        return value;
    }

    private static BigDecimal number(SheetReader.Row row, String column, String max) {
        String value = row.get(column).replace(",", "");
        if (value.isBlank()) return null;
        BigDecimal result;
        try {
            result = new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(column + " must be a number.");
        }
        if (result.signum() < 0 || result.compareTo(new BigDecimal(max)) > 0)
            throw new IllegalArgumentException(column + " must be between 0 and " + max + ".");
        return result;
    }

    private Map<String, Object> specifications(String value) {
        if (value.isBlank()) return null;
        try {
            return json.readValue(value, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("specifications must be a JSON object.");
        }
    }

    private MultipartFile toMultipart(byte[] data, String sku) {
        String ext;
        if (data.length > 2 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8) ext = "jpeg";
        else if (data.length > 2 && (data[0] & 0xFF) == 0x89 && data[1] == 'P') ext = "png";
        else if (data.length > 12 && data[0] == 'R' && data[8] == 'W' && data[9] == 'E') ext = "webp";
        else throw new IllegalArgumentException("Image must be JPG, PNG or WebP.");

        return new ByteArrayMultipartFile(data, sku + "." + ext, "image/" + ext);
    }


}
