// File: ApplicationService.java
package com.jobportal.services;

import com.jobportal.enums.ApplicationStatus;
import com.jobportal.models.Applicant;
import com.jobportal.models.Application;
import com.jobportal.models.Job;

/**
 * Handles applying to jobs and company actions on applications
 */
public class ApplicationService {
    private final DataManager dm = DataManager.getInstance();

    public Application applyToJob(Applicant applicant, String jobId, String resumeText) {
        Job j = dm.getJob(jobId);
        if (j == null) throw new IllegalArgumentException("Job not found");
        Application app = new Application(jobId, applicant.getId(), resumeText);
        dm.addApplication(app);
        applicant.appliedTo(jobId);

        // notify company (if we wanted to implement CompanyObserver we'd extend pattern)
        // keep simple: leave application in store and company dashboard will fetch.

        dm.saveToFile();
        return app;
    }

    public void setApplicationStatus(String applicationId, ApplicationStatus status) {
        Application a = dm.getApplication(applicationId);
        if (a == null) throw new IllegalArgumentException("Application not found");
        a.setStatus(status);
        
        // Notify the applicant about status change
        Applicant applicant = (Applicant) dm.getUserById(a.getApplicantId());
        Job job = dm.getJob(a.getJobId());
        if (applicant != null && job != null) {
            String message = String.format("Your application status for '%s' at %s: %s", 
                job.getTitle(), 
                job.getCompanyName(), 
                status.toString().toLowerCase());
            applicant.update(message);
        }
        
        dm.saveToFile();
    }
}
