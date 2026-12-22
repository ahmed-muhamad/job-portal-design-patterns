// File: SalaryPrioritySearchStrategy.java
package com.jobportal.strategy;

import com.jobportal.models.Job;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Salary-focused search: prioritizes jobs by highest salary first
 */
public class SalaryPrioritySearchStrategy implements JobSearchStrategy {
    @Override
    public List<Job> search(List<Job> allJobs, String keyword, String location, String jobType, double minSalary, double maxSalary) {
        return allJobs.stream()
                .filter(Job::isActive)
                .filter(j -> (keyword == null || keyword.isEmpty()) ||
                        j.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                        (j.getDescription()!=null && j.getDescription().toLowerCase().contains(keyword.toLowerCase())))
                .filter(j -> (location == null || location.isEmpty()) || 
                        (j.getLocation()!=null && j.getLocation().toLowerCase().contains(location.toLowerCase())))
                .filter(j -> (jobType == null || jobType.isEmpty()) || 
                        (j.getJobType()!=null && j.getJobType().equalsIgnoreCase(jobType)))
                .filter(j -> (minSalary <= 0 || j.getMaxSalary() >= minSalary))
                .filter(j -> (maxSalary <= 0 || j.getMinSalary() <= maxSalary))
                .sorted(Comparator.comparingDouble(Job::getMaxSalary).reversed()) // Sort by highest salary
                .collect(Collectors.toList());
    }
}
