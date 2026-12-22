// File: Company.java
package com.jobportal.models;

import java.util.ArrayList;
import java.util.List;

public class Company extends User {
    private static final long serialVersionUID = 1L;
    private CompanyProfile profile;
    private List<String> postedJobIds = new ArrayList<>();

    public Company(String username, String password, String email, String displayName) {
        super(username, password, email, displayName);
        this.profile = new CompanyProfile();
    }

    public CompanyProfile getProfile() { return profile; }
    public List<String> getPostedJobIds() { return postedJobIds; }
    public void addPostedJob(String jobId) { postedJobIds.add(jobId); }
    public void removePostedJob(String jobId) { postedJobIds.remove(jobId); }
}
