package com.example.rapicon.Controller;

import com.example.rapicon.DTO.SystemSettingRequest;
import com.example.rapicon.Service.SystemSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SystemSettingController {

    private final SystemSettingService settingService;

    public ResponseEntity<?> createSystemSetting(@Valid @RequestBody SystemSettingRequest request){
        try{
            settingService.createSystemSetting(request);
            return ResponseEntity.ok("System Setting is creates successfully");
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
