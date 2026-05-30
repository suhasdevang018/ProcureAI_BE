package com.example.ProcureAI.controllers;

import com.example.ProcureAI.DTO.RpfRequest;
import com.example.ProcureAI.models.Vendor;
import com.example.ProcureAI.services.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VendorController {
    @Autowired
    VendorService vendorService;

    @PostMapping("/admin/vendor")
    public ResponseEntity<String> postVendor(@RequestBody Vendor vendor){
        vendorService.createVendor(vendor);
        return new ResponseEntity<>("Vendor Created Successfully!!", HttpStatus.CREATED);
    }

    @GetMapping("/vendor")
    public ResponseEntity<List<Vendor>> getVendor(){
        List<Vendor> vendors = vendorService.getAllVendors();
        return new ResponseEntity<>(vendors, HttpStatus.OK);
    }

    @PutMapping("/admin/vendor/{vendorId}")
    public ResponseEntity<String> updateVendor(@RequestBody Vendor vendor, @PathVariable Long vendorId){
        vendorService.updateVendor(vendor, vendorId);
        return new ResponseEntity<>("Vendor Updated successfully!!",HttpStatus.OK);
    }

    @DeleteMapping("/admin/vendor/{vendorId}")
    public ResponseEntity<String> updateVendor(@PathVariable Long vendorId){
        vendorService.deleteVendor(vendorId);
        return new ResponseEntity<>("Vendor Deleted successfully!!",HttpStatus.OK);
    }
}
