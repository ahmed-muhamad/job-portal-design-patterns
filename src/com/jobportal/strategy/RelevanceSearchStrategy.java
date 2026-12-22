// File: RelevanceSearchStrategy.java
package com.jobportal.strategy;

import com.jobportal.models.Job;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Relevance-focused search: prioritizes exact keyword matches in title
 */
public class RelevanceSearchStrategy implements JobSearchStrategy {
    @Override
    public List<Job> search(List<Job> allJobs, String keyword, String location, String jobType, double minSalary, double maxSalary) {
        List<Job> filtered = allJobs.stream()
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
                .collect(Collectors.toList());
        
        // Sort by relevance: title matches first, then description matches
        if (keyword != null && !keyword.isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            filtered.sort((j1, j2) -> {
                boolean j1TitleMatch = j1.getTitle().toLowerCase().contains(lowerKeyword);
                boolean j2TitleMatch = j2.getTitle().toLowerCase().contains(lowerKeyword);
                if (j1TitleMatch && !j2TitleMatch) return -1;
                if (!j1TitleMatch && j2TitleMatch) return 1;
                return 0;
            });
        }
        
        return filtered;
    }
}
