// File: ApplicantProfile.java
package com.jobportal.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ApplicantProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    private String summary = "";
    private String resumeText = "";
    private List<String> skills = new ArrayList<>();
    private String location = "";

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getResumeText() { return resumeText; }
    public void setResumeText(String resumeText) { this.resumeText = resumeText; }
    public List<String> getSkills() { return skills; }
    public void setLocation(String location) { this.location = location; }
    public String getLocation() { return location; }
}
