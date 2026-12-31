package com.example.rapicon.MaterialSupply.Controller;

import com.example.rapicon.MaterialSupply.DTO.VendorResponse;
import com.example.rapicon.MaterialSupply.DTO.VendorUpdateRequest;
import com.example.rapicon.MaterialSupply.Service.MaterialVendorService;
import com.example.rapicon.Security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MaterialVendorController {

    private final MaterialVendorService vendorService;

    @PutMapping("/material/vendor/update")
    public ResponseEntity<VendorResponse> updateVendor(@Valid @RequestBody VendorUpdateRequest request, Authentication authentication){
        try{
            Long id = ( (UserDetailsImpl)authentication.getPrincipal()).getId();
            return ResponseEntity.ok(vendorService.updateVendor(id, request));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/material/vendor")
    public ResponseEntity<VendorResponse> getVendor(Authentication authentication){
        try{
            Long id = ((UserDetailsImpl) authentication.getPrincipal()).getId();
            return ResponseEntity.ok(VendorResponse.fromEntity(vendorService.getVendorById(id)));
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
