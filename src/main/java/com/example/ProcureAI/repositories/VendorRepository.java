package com.example.ProcureAI.repositories;

import com.example.ProcureAI.models.Rpf;
import com.example.ProcureAI.models.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor,Long> {
}
