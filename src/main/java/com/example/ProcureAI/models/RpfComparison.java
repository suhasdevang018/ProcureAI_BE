package com.example.ProcureAI.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class RpfComparison {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long rpfId;
    private String vendorCombinationHash;
    @Lob
    private String comparisonOutput;
    private LocalDateTime createdAt;

    public RpfComparison() {
    }

    public RpfComparison(Long rpfId, String vendorCombinationHash, String comparisonOutput, LocalDateTime createdAt) {
        this.rpfId = rpfId;
        this.vendorCombinationHash = vendorCombinationHash;
        this.comparisonOutput = comparisonOutput;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRpfId() {
        return rpfId;
    }

    public void setRpfId(Long rpfId) {
        this.rpfId = rpfId;
    }

    public String getVendorCombinationHash() {
        return vendorCombinationHash;
    }

    public void setVendorCombinationHash(String vendorCombinationHash) {
        this.vendorCombinationHash = vendorCombinationHash;
    }

    public String getComparisonOutput() {
        return comparisonOutput;
    }

    public void setComparisonOutput(String comparisonOutput) {
        this.comparisonOutput = comparisonOutput;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
