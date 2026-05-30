package com.example.ProcureAI.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Rpf {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rpfId;
    private String description;
    @Lob
    private String structuredJson;
    private String vendors;
    private LocalDateTime createdAt;

    public Rpf() {
    }

    public Rpf(Long rpfId, String description, String structuredJson, String vendors, LocalDateTime createdAt) {
        this.rpfId = rpfId;
        this.description = description;
        this.structuredJson = structuredJson;
        this.vendors = vendors;
        this.createdAt = createdAt;
    }

    public Rpf(String description, String structuredJson, String vendors, LocalDateTime createdAt) {
        this.description = description;
        this.structuredJson = structuredJson;
        this.vendors = vendors;
        this.createdAt = createdAt;
    }

    public Long getRpfId() {
        return rpfId;
    }

    public void setRpfId(Long rpfId) {
        this.rpfId = rpfId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStructuredJson() {
        return structuredJson;
    }

    public void setStructuredJson(String structuredJson) {
        this.structuredJson = structuredJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getVendors() {
        return vendors;
    }

    public void setVendors(String vendors) {
        this.vendors = vendors;
    }
}
