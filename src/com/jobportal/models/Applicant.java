// File: Applicant.java
package com.jobportal.models;

import com.jobportal.observer.JobObserver;
import java.util.ArrayList;
import java.util.List;

public class Applicant extends User implements JobObserver {
    private static final long serialVersionUID = 1L;
    private ApplicantProfile profile;
    private List<String> savedJobIds = new ArrayList<>();
    private List<String> appliedJobIds = new ArrayList<>();
    private List<String> notifications = new ArrayList<>();

    public Applicant(String username, String password, String email, String displayName) {
        super(username, password, email, displayName);
        this.profile = new ApplicantProfile();
    }

    public ApplicantProfile getProfile() { return profile; }
    public List<String> getSavedJobIds() { return savedJobIds; }
    public List<String> getSavedJobs() { return savedJobIds; } // Alias for compatibility
    public List<String> getAppliedJobIds() { return appliedJobIds; }

    public void saveJob(String jobId) {
        if (!savedJobIds.contains(jobId)) savedJobIds.add(jobId);
    }

    public void unsaveJob(String jobId) {
        savedJobIds.remove(jobId);
    }

    public void appliedTo(String jobId) {
        if (!appliedJobIds.contains(jobId)) appliedJobIds.add(jobId);
    }

    @Override
    public void update(String message) {
        notifications.add(message);
    }

    public List<String> getNotifications() { return notifications; }
}
