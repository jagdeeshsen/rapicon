package com.example.rapicon.MaterialSupply.DTO;

import com.example.rapicon.MaterialSupply.Entity.MaterialVendor;
import lombok.Data;

import java.time.Instant;

@Data
public class VendorResponse {

    private Long id;
    private String fullName;
    private String username;
    private String phone;
    private String email;

    private String businessName;
    private String since;
    private String businessAddress;

    private String gstNumber;

    // Mask sensitive information
    private String panCard;
    private String accountNumber;

    private String ifscNumber;
    private String branchName;
    private String bankName;

    private boolean active;
    private Instant createdAt;

    public static VendorResponse fromEntity(MaterialVendor vendor) {

        VendorResponse response = new VendorResponse();

        response.setId(vendor.getId());
        response.setFullName(vendor.getFullName());
        response.setUsername(vendor.getUsername());
        response.setPhone(vendor.getPhone());
        response.setEmail(vendor.getEmail());

        response.setBusinessName(vendor.getBusinessName());
        response.setSince(vendor.getSince());
        response.setBusinessAddress(vendor.getBusinessAddress());

        response.setGstNumber(vendor.getGstNumber());

        // Mask PAN and bank account before returning
        response.setPanCard(maskPan(vendor.getPanCard()));
        response.setAccountNumber(maskAccount(vendor.getAccountNumber()));

        response.setIfscNumber(vendor.getIfscNumber());
        response.setBankName(vendor.getBankName());
        response.setBranchName(vendor.getBranchName());

        response.setActive(vendor.isActive());
        response.setCreatedAt(vendor.getCreatedAt());

        return response;
    }

    private static String maskPan(String pan) {
        if (pan == null || pan.length() < 4) return null;
        return "XXXXX" + pan.substring(pan.length() - 5);
    }

    private static String maskAccount(String account) {
        if (account == null || account.length() < 4) return null;
        return "XXXX" + account.substring(account.length() - 4);
    }

}
