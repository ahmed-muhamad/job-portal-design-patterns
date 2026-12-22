// File: JobService.java
package com.jobportal.services;

import com.jobportal.models.Applicant;
import com.jobportal.models.Company;
import com.jobportal.models.Job;
import com.jobportal.strategy.DefaultSearchStrategy;
import com.jobportal.strategy.JobSearchStrategy;
import java.util.*;

/**
 * Handles job posting, search, edit, and notifications
 * Uses Strategy Pattern for flexible search algorithms
 */
public class JobService {
    private final DataManager dm = DataManager.getInstance();
    private JobSearchStrategy searchStrategy;

    public JobService() {
        this.searchStrategy = new DefaultSearchStrategy(); // Default strategy
    }

    public void setSearchStrategy(JobSearchStrategy strategy) {
        this.searchStrategy = strategy;
    }

    public Job postJob(String title, Company company, String location, String description, String jobType, double minSalary, double maxSalary) {
        Job j = new Job(title, company.getId(), company.getDisplayName());
        j.setLocation(location);
        j.setDescription(description);
        j.setJobType(jobType);
        j.setMinSalary(minSalary);
        j.setMaxSalary(maxSalary);

        dm.addJob(j);
        company.addPostedJob(j.getId());
        dm.saveToFile();
        return j;
    }

    public void editJob(Job job) {
        // modifications on job object will call notifyObservers
        dm.addJob(job);
    }

    public void removeJob(Company company, String jobId) {
        Job j = dm.getJob(jobId);
        if (j == null) return;
        if (!j.getCompanyId().equals(company.getId())) throw new SecurityException("Not allowed");
        dm.removeJob(jobId);
        company.removePostedJob(jobId);
        dm.saveToFile();
    }

    public List<Job> search(String keyword, String location, String jobType, double minSalary, double maxSalary) {
        // Use the Strategy Pattern for search
        List<Job> allJobsList = new ArrayList<>(dm.getAllJobs());
        return searchStrategy.search(allJobsList, keyword, location, jobType, minSalary, maxSalary);
    }

    public Job getJobById(String id) { return dm.getJob(id); }

    public void subscribeApplicantToJob(Applicant applicant, String jobId) {
        Job j = dm.getJob(jobId);
        if (j == null) throw new IllegalArgumentException("Job not found");
        j.registerObserver(applicant);
    }

    public void unsubscribeApplicantFromJob(Applicant applicant, String jobId) {
        Job j = dm.getJob(jobId);
        if (j == null) return;
        j.removeObserver(applicant);
    }

    public List<Job> getAllJobs() {
        return new ArrayList<>(dm.getAllJobs());
    }
}
