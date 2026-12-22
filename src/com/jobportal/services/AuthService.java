// File: AuthService.java
package com.jobportal.services;

import com.jobportal.factory.UserFactory;
import com.jobportal.models.User;

/**
 * Simple authentication service
 */
public class AuthService {
    private final DataManager dm = DataManager.getInstance();

    public User register(UserFactory.UserType type, String username, String password, String email, String displayName) {
        if (dm.getUserByUsername(username) != null) throw new IllegalArgumentException("Username already used");
        User u = UserFactory.createUser(type, username, password, email, displayName);
        dm.addUser(u);
        return u;
    }

    public User login(String username, String password) {
        User u = dm.getUserByUsername(username);
        if (u == null) throw new IllegalArgumentException("No such user");
        if (!u.checkPassword(password)) throw new IllegalArgumentException("Wrong password");
        return u;
    }
}
