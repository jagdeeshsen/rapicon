package com.example.rapicon.DTO;

import com.example.rapicon.Models.SystemSetting;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

@Data
@RequiredArgsConstructor
public class SystemSettingResponse {

    private String settingKey;
    private String settingValue;
    private String description;
    private String updatedBy;
    protected Instant updatedAt;

    public static SystemSettingResponse fromEntity(SystemSetting setting){
        SystemSettingResponse response = new SystemSettingResponse();

        response.setSettingKey(setting.getSettingKey());
        response.setSettingValue(setting.getSettingValue());
        response.setDescription(setting.getDescription());
        response.setUpdatedBy(setting.getUpdatedBy());
        response.setUpdatedAt(setting.getUpdatedAt());
        return response;
    }
}
