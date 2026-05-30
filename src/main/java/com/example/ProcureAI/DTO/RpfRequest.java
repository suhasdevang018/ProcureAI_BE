package com.example.ProcureAI.DTO;

import org.antlr.v4.runtime.misc.NotNull;
import org.hibernate.annotations.NotFound;

public class RpfRequest {
    @NotNull
    private String description;
    @NotNull
    private String[] vendorEmails;

    public RpfRequest() {
    }

    public RpfRequest(String description, String[] vendorEmails) {
        this.description = description;
        this.vendorEmails = vendorEmails;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String[] getVendorEmails() {
        return vendorEmails;
    }

    public void setVendorEmails(String[] vendorEmails) {
        this.vendorEmails = vendorEmails;
    }
}
