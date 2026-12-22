// File: DataManager.java
package com.jobportal.services;

import com.jobportal.models.Application;
import com.jobportal.models.Job;
import com.jobportal.models.User;
import java.io.*;
import java.util.*;

/**
 * Singleton pattern - central storage & persistence
 * Stores maps of users, jobs, and applications.
 */
public class DataManager implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "jobportal_data.bin";
    private static DataManager INSTANCE;

    // Data stores
    private Map<String, User> users = new HashMap<>();
    private Map<String, Job> jobs = new HashMap<>();
    private Map<String, Application> applications = new HashMap<>();

    private DataManager() { }

    public static synchronized DataManager getInstance() {
        if (INSTANCE == null) {
            // try load
            INSTANCE = loadFromFile();
            if (INSTANCE == null) INSTANCE = new DataManager();
        }
        return INSTANCE;
    }

    // ---------- CRUD for users ----------
    public void addUser(User u) { users.put(u.getId(), u); saveToFile(); }
    public User getUserById(String id) { return users.get(id); }
    public User getUserByUsername(String username) {
        for (User u : users.values()) if (u.getUsername().equals(username)) return u;
        return null;
    }
    public Collection<User> getAllUsers() { return users.values(); }

    // ---------- CRUD for jobs ----------
    public void addJob(Job j) { jobs.put(j.getId(), j); saveToFile(); }
    public Job getJob(String id) { return jobs.get(id); }
    public Collection<Job> getAllJobs() { return jobs.values(); }
    public void removeJob(String id) { jobs.remove(id); saveToFile(); }

    // ---------- CRUD for applications ----------
    public void addApplication(Application a) { applications.put(a.getId(), a); saveToFile(); }
    public Application getApplication(String id) { return applications.get(id); }
    public Collection<Application> getAllApplications() { return applications.values(); }
    public List<Application> getApplicationsForJob(String jobId) {
        List<Application> out = new ArrayList<>();
        for (Application a : applications.values()) if (a.getJobId().equals(jobId)) out.add(a);
        return out;
    }
    public List<Application> getApplicationsForApplicant(String applicantId) {
        List<Application> out = new ArrayList<>();
        for (Application a : applications.values()) if (a.getApplicantId().equals(applicantId)) out.add(a);
        return out;
    }

    // Persist to file
    public synchronized void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this);
        } catch (Exception e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    private static DataManager loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            DataManager dm = (DataManager) ois.readObject();
            // transient lists inside Job objects need to be re-initialized
            for (Job j : dm.jobs.values()) {
                // reinit observers list (transient)
                // job class handles null-checks
            }
            return dm;
        } catch (Exception e) {
            System.err.println("Failed to load saved data: " + e.getMessage());
            return null;
        }
    }

    // For simple debugging
    @Override
    public String toString() {
        return String.format("DataManager{users=%d, jobs=%d, applications=%d}", users.size(), jobs.size(), applications.size());
    }
}
