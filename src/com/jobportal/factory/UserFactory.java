// File: UserFactory.java
package com.jobportal.factory;

import com.jobportal.models.Applicant;
import com.jobportal.models.Company;
import com.jobportal.models.User;

/**
 * Factory Method Pattern - creates Applicant or Company
 */
public class UserFactory {
    public enum UserType { APPLICANT, COMPANY }

    public static User createUser(UserType type, String username, String password, String email, String displayName) {
        switch (type) {
            case APPLICANT:
                return new Applicant(username, password, email, displayName);
            case COMPANY:
                return new Company(username, password, email, displayName);
            default:
                throw new IllegalArgumentException("Unknown user type: " + type);
        }
    }
}
