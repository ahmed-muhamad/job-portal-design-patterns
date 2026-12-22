// File: JobSearchStrategy.java
package com.jobportal.strategy;

import com.jobportal.models.Job;
import java.util.List;

/**
 * Strategy Pattern - defines different job search algorithms
 */
public interface JobSearchStrategy {
    List<Job> search(List<Job> allJobs, String keyword, String location, String jobType, double minSalary, double maxSalary);
}
