package com.example.rapicon.MaterialSupply.DTO;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public record Address(@NotBlank String name,
                      @NotBlank String phone,
                      @NotBlank String line1,
                      @NotBlank String city,
                      @NotBlank @Pattern(regexp = "\\d{2}") String stateCode,
                      @NotBlank @Pattern(regexp = "\\d{6}") String pincode) {
}
