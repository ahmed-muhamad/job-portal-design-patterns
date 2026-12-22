// File: JobSubject.java
package com.jobportal.observer;

public interface JobSubject {
    void registerObserver(JobObserver o);
    void removeObserver(JobObserver o);
    void notifyObservers(String message);
}
