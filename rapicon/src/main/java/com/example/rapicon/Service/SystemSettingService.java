package com.example.rapicon.Service;

import com.example.rapicon.DTO.SystemSettingRequest;
import com.example.rapicon.DTO.SystemSettingResponse;
import com.example.rapicon.Models.SystemSetting;
import com.example.rapicon.Repository.SystemSettingRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemSettingService {

    private final SystemSettingRepo repo;

    @Transactional
    public void createSystemSetting(SystemSettingRequest request){
        SystemSetting systemSetting = repo.findBySettingKey(request.getSettingKey().toUpperCase());

        if(systemSetting != null){
            throw new RuntimeException("System setting key: " + request.getSettingKey() + " is already present try with different key");
        }

        SystemSetting setting = new SystemSetting();
        setting.setSettingKey(request.getSettingKey().toUpperCase());
        setting.setSettingValue(request.getSettingValue());
        setting.setDescription(request.getDescription());
        setting.setUpdatedBy(request.getUpdatedBy());
        setting.setUpdatedAt(Instant.now());
        repo.save(setting);
    }

    public SystemSettingResponse findBySettingKey(String settingKey){
        SystemSetting setting = repo.findBySettingKey(settingKey.toUpperCase());
        return SystemSettingResponse.fromEntity(setting);
    }

    public List<SystemSetting> getAllSettings(){
        return repo.findAll();
    }



}
