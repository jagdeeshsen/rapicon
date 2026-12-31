package com.example.rapicon.MaterialSupply.Service;

import com.example.rapicon.CustomExceptions.ResourceNotFoundException;
import com.example.rapicon.MaterialSupply.DTO.VendorRequest;
import com.example.rapicon.MaterialSupply.DTO.VendorResponse;
import com.example.rapicon.MaterialSupply.DTO.VendorUpdateRequest;
import com.example.rapicon.MaterialSupply.Entity.MaterialVendor;
import com.example.rapicon.MaterialSupply.Repository.MaterialVendorRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MaterialVendorService {

    private final MaterialVendorRepo repo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(VendorRequest request){
        try{
            MaterialVendor vendor = new MaterialVendor();

            vendor.setFullName(request.getFullName());
            vendor.setUsername(request.getUsername());
            vendor.setPassword(passwordEncoder.encode(request.getPassword()));
            vendor.setEmail(request.getEmail());
            vendor.setPhone(request.getPhone());

            vendor.setBusinessName(request.getBusinessName());
            vendor.setBusinessAddress(request.getBusinessAddress());
            vendor.setSince(request.getSince());

            vendor.setGstNumber(request.getGstNumber());
            vendor.setPanCard(request.getPanCard());
            vendor.setBankName(request.getBankName());
            vendor.setBranchName(request.getBranchName());
            vendor.setAccountNumber(request.getAccountNumber());
            vendor.setIfscNumber(request.getIfscNumber());
            vendor.setActive(true);

            vendor.setCreatedAt(Instant.now());

            repo.save(vendor);
        }catch (RuntimeException e){
            throw new RuntimeException(e.getMessage());
        }
    }

    public MaterialVendor getVendorById(Long id){
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vendor not found with this id: "+ id));
    }

    public MaterialVendor getVendorByUsername(String username){
        return repo.findByUsername(username);
    }

    @Transactional
    public VendorResponse updateVendor( Long id, VendorUpdateRequest request){
        MaterialVendor vendor = getVendorById(id);

        vendor.setFullName(request.getFullName());
        vendor.setEmail(request.getEmail());
        vendor.setPhone(request.getPhone());
        vendor.setBusinessName(request.getBusinessName());

        if(request.getUsername() != null){
            vendor.setUsername(request.getUsername());
        }

        if(request.getSince() != null){
            vendor.setSince(request.getSince());
        }

        if(request.getBusinessAddress() != null){
            vendor.setBusinessAddress(request.getBusinessAddress());
        }

        if(request.getGstNumber() != null){
            vendor.setGstNumber(request.getGstNumber());
        }

        if(request.getPanCard() != null){
            vendor.setPanCard(request.getPanCard());
        }

        if(request.getBankName() != null){
            vendor.setBankName(request.getBankName());
        }

        if(request.getBranchName() != null){
            vendor.setBranchName(request.getBranchName());
        }

        if(request.getAccountNumber() != null){
            vendor.setAccountNumber(request.getAccountNumber());
        }

        if(request.getIfscNumber() != null){
            vendor.setIfscNumber(request.getIfscNumber());
        }

        return VendorResponse.fromEntity(repo.save(vendor));
    }
}
