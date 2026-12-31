package com.example.rapicon.DTO;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SystemSettingRequest {

    @NotBlank(message = "Setting key must be required")
    private String settingKey;

    @NotBlank(message = "Setting value must be required")
    private String settingValue;

    private String description;
    private String updatedBy;
}
