// File: Job.java
package com.jobportal.models;

import com.jobportal.observer.JobObserver;
import com.jobportal.observer.JobSubject;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Job acts as Subject in Observer pattern so applicants can register for notifications
 * when job is updated.
 */
public class Job implements Serializable, JobSubject {
    private static final long serialVersionUID = 1L;
    private final String id;
    private String title;
    private String companyId;
    private String companyName;
    private String location;
    private String description;
    private String responsibilities;
    private String qualifications;
    private String jobType; // e.g., Full-time, Part-time
    private double minSalary = 0;
    private double maxSalary = 0;
    private boolean active = true;

    // Observer list
    private transient List<JobObserver> observers = new ArrayList<>();

    public Job(String title, String companyId, String companyName) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.companyId = companyId;
        this.companyName = companyName;
        this.observers = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) {
        this.title = title;
        notifyObservers("Job '" + title + "' updated.");
    }
    public String getCompanyId() { return companyId; }
    public String getCompanyName() { return companyName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; notifyObservers("Location updated for job: " + title); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; notifyObservers("Description updated for job: " + title); }
    public String getResponsibilities() { return responsibilities; }
    public void setResponsibilities(String responsibilities) { this.responsibilities = responsibilities; notifyObservers("Responsibilities updated for job: " + title); }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; notifyObservers("Qualifications updated for job: " + title); }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; notifyObservers("Job type updated for job: " + title); }
    public double getMinSalary() { return minSalary; }
    public void setMinSalary(double minSalary) { this.minSalary = minSalary; }
    public double getMaxSalary() { return maxSalary; }
    public void setMaxSalary(double maxSalary) { this.maxSalary = maxSalary; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; notifyObservers("Job '" + title + "' is now " + (active ? "active" : "inactive")); }

    // Observer pattern methods
    @Override
    public void registerObserver(JobObserver o) {
        if (observers == null) observers = new ArrayList<>();
        if (!observers.contains(o)) observers.add(o);
    }

    @Override
    public void removeObserver(JobObserver o) {
        if (observers != null) observers.remove(o);
    }

    @Override
    public void notifyObservers(String message) {
        if (observers == null) return;
        for (JobObserver o : observers) {
            try {
                o.update("Job [" + title + "]: " + message);
            } catch (Exception e) {
                // ignore
            }
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] %s @ %s (%s) - %s", id, title, companyName, location, jobType);
    }
}
