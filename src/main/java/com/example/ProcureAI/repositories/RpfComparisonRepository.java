package com.example.ProcureAI.repositories;

import com.example.ProcureAI.models.Rpf;
import com.example.ProcureAI.models.RpfComparison;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RpfComparisonRepository extends JpaRepository<RpfComparison,Long> {
    // Add this to RpfComparisonRepository.java
    Optional<RpfComparison> findByRpfId(Long rpfId);
}
