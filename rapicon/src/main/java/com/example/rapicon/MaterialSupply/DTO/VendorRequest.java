package com.example.rapicon.MaterialSupply.DTO;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class VendorRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String phone;

    @NotBlank
    private String email;

    @NotBlank
    private String businessName;

    private String since;
    private String businessAddress;

    private String gstNumber;
    private String panCard;
    private String accountNumber;
    private String ifscNumber;
    private String branchName;
    private String bankName;
}
