// File: CompanyProfile.java
package com.jobportal.models;

import java.io.Serializable;

public class CompanyProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    private String description = "";
    private String contactEmail = "";
    private String logoPath = "";

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }
}
