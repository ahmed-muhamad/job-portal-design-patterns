// File: Application.java
package com.jobportal.models;

import com.jobportal.enums.ApplicationStatus;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class Application implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String jobId;
    private final String applicantId;
    private final Date appliedAt;
    private String resumeText;
    private ApplicationStatus status;

    public Application(String jobId, String applicantId, String resumeText) {
        this.id = UUID.randomUUID().toString();
        this.jobId = jobId;
        this.applicantId = applicantId;
        this.resumeText = resumeText;
        this.appliedAt = new Date();
        this.status = ApplicationStatus.SUBMITTED;
    }

    public String getId() { return id; }
    public String getJobId() { return jobId; }
    public String getApplicantId() { return applicantId; }
    public Date getAppliedAt() { return appliedAt; }
    public String getResumeText() { return resumeText; }
    public void setResumeText(String resumeText) { this.resumeText = resumeText; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }
}
