package com.example.rapicon.MaterialSupply.Service;

import com.example.rapicon.DTO.SystemSettingResponse;
import com.example.rapicon.Enum.OrderStatus;
import com.example.rapicon.Enum.PaymentStatus;
import com.example.rapicon.Enum.Status;
import com.example.rapicon.MaterialSupply.DTO.Address;
import com.example.rapicon.MaterialSupply.DTO.OrderRequest;
import com.example.rapicon.MaterialSupply.DTO.OrderResponse;
import com.example.rapicon.MaterialSupply.Entity.*;
import com.example.rapicon.MaterialSupply.Repository.CartRepo;
import com.example.rapicon.MaterialSupply.Repository.MaterialOrderRepo;
import com.example.rapicon.Service.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MaterialOrderService {
    private final MaterialOrderRepo repo;
    private final CartRepo cartRepo;
    private final SystemSettingService systemSettingService;


    @Transactional
    public OrderResponse placeOrder(Long userId, String key, OrderRequest request){

        if (key == null || key.isBlank() || key.length() > 80) {
            throw error(HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 80 characters");
        }

        // Locking the cart first makes duplicate requests from one user wait here.
        Cart cart = cartRepo.lockByUserId(userId)
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Cart is empty"));

        String hash = sha256(request.toString());
        Optional<MaterialOrder> existing = repo.findByUserIdAndIdempotencyKey(userId, key);

        if (existing.isPresent()) {
            if (!existing.get().getRequestHash().equals(hash)) {
                throw error(HttpStatus.CONFLICT, "Idempotency-Key was used for a different request");
            }
            return OrderResponse.fromEntity(existing.get());
        }
        if (cart.getItems().isEmpty()) {
            throw error(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        MaterialOrder order = newOrder(userId, key, hash, request);

        // A fixed locking order reduces deadlocks between concurrent checkouts.
        List<MaterialCartItem> items = cart.getItems();

        for (MaterialCartItem item : items) {
            addLine(order, item);
        }

        // Calculate subtotal
        BigDecimal subtotal = order.getItems()
                .stream()
                .map(MaterialOrderItem:: getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate total tax
        BigDecimal totalTax = order.getItems()
                .stream()
                .map(MaterialOrderItem::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Set platform fee
        SystemSettingResponse setting = systemSettingService.findBySettingKey("PLATFORM_FEE");
        BigDecimal platformFee = new BigDecimal(setting.getSettingValue()).setScale(2, RoundingMode.HALF_UP);

        if(platformFee.compareTo(BigDecimal.ZERO) <0){
            throw new IllegalStateException("Invalid platform fee configuration");
        }
        order.setPlatformFee(platformFee);

        // Calculate Grant total
        BigDecimal grandTotal = subtotal.add(totalTax).add(platformFee);

        // Set all amounts to order
        order.setSubtotal(subtotal);
        order.setGst(totalTax);
        order.setGrandTotal(grandTotal);

        // Clear cart
        cart.getItems().clear();

        return OrderResponse.fromEntity(repo.save(order));
    }

    public Page<MaterialOrder> getOrders(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return repo.findAll(pageable);
    }

    private static Map<String, Object> toMap(Address a) {
        return Map.of("name", a.name(), "phone", a.phone(), "line1", a.line1(),
                "city", a.city(), "stateCode", a.stateCode(), "pinCode", a.pincode());
    }

    private MaterialOrder newOrder(Long userId, String key, String hash, OrderRequest request) {
        MaterialOrder order = new MaterialOrder();

        String date = LocalDate.now(ZoneId.of("Asia/Kolkata")).format(DateTimeFormatter.BASIC_ISO_DATE);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);

        order.setOrderNumber("ORD-" + date + "-" + random);
        order.setUserId(userId);
        order.setIdempotencyKey(key);
        order.setRequestHash(hash);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.PENDING);
        order.setBillingAddress(toMap(request.getBillingAddress()));
        order.setShippingAddress(toMap(request.getShippingAddress()));
        order.setBuyerGstin(request.getBuyerGstin());
        return order;
    }

    private void addLine(MaterialOrder order, MaterialCartItem item) {
        BigDecimal qty = item.getQty();
        MaterialProduct product = item.getProduct();

        if ( product.getStatus() != Status.APPROVED) {
            throw error(HttpStatus.CONFLICT, product.getName() + " is unavailable");
        }

        if (qty.compareTo(product.getMinOrderQty()) < 0
                || qty.remainder(product.getQtyStep()).signum() != 0) {
            throw error(HttpStatus.CONFLICT, "Invalid quantity for " + product.getName());
        }

        if (product.getGstRate() == null) {
            throw error(HttpStatus.CONFLICT, "GST rate is missing for " + product.getName());
        }

        BigDecimal totalTax = GstCalculator.calculateTotalGst(product.getPrice(), qty, product.getGstRate());
        BigDecimal totalAmount = product.getPrice().multiply(qty).setScale(2, RoundingMode.HALF_UP);

        MaterialOrderItem line = new MaterialOrderItem();

        line.setMaterialOrder(order);
        line.setProduct(product);
        line.setProductName(product.getName());
        line.setSku(product.getSku());
        line.setUnit(product.getUnit());
        line.setHsnCode(product.getHsnCode());
        line.setImage(product.getImageUrl());

        line.setGstRate(product.getGstRate());
        line.setUnitPrice(product.getPrice());

        line.setQty(qty);
        line.setShippedQty(qty);

        line.setTaxAmount(totalTax);
        line.setTotalAmount(totalAmount);

        // Add item to order
        order.getItems().add(line);
    }


    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}


