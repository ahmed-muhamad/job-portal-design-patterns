// File: User.java
package com.jobportal.models;

import java.io.Serializable;
import java.util.UUID;

public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    protected final String id;
    protected String username;
    protected String password; // in real app: hashed
    protected String email;
    protected String displayName;

    public User(String username, String password, String email, String displayName) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.password = password;
        this.email = email;
        this.displayName = displayName;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public boolean checkPassword(String pw) { return password.equals(pw); }
    public void setPassword(String p) { password = p; }
    public String getEmail() { return email; }
    public void setEmail(String e) { email = e; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String d) { displayName = d; }
}
