package com.example.ProcureAI.services;

import com.example.ProcureAI.models.Vendor;
import com.example.ProcureAI.repositories.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VendorService {
    @Autowired
    VendorRepository vendorRepository;
    public void createVendor(Vendor vendor){
        vendorRepository.save(vendor);
    }

    public List<Vendor> getAllVendors() {
        List<Vendor> vendors = vendorRepository.findAll();
        return vendors;
    }

    public void updateVendor(Vendor vendor, Long vendorId) {
        Vendor vendors = vendorRepository.findById(vendorId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Resource Not Found to Update the Vendor!"));
        if(vendor.getVendorName() != null && !vendor.getVendorName().isEmpty())
            vendors.setVendorName(vendor.getVendorName());
        if(vendor.getVendorEmail() != null && !vendor.getVendorEmail().isEmpty())
            vendors.setVendorEmail(vendor.getVendorEmail());

        vendorRepository.save(vendors);
    }

    public void deleteVendor(Long vendorId) {
        Vendor vendor = vendorRepository.findById(vendorId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Resource Not Found to Delete the Vendor!"));
        vendorRepository.delete(vendor);
    }
}
