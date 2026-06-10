package edu.model;

public class Session {
    public final int    userId;
    public final String username;
    public       String role;

    public Session(int userId, String username, String role) {
        this.userId   = userId;
        this.username = username;
        this.role     = role;
    }

    public boolean isAdmin()    { return "admin".equals(role); }
    public boolean isDirector() { return "director".equals(role); }
    public boolean isRector()   { return "rector".equals(role); }
    public boolean canEdit()    { return isAdmin() || isDirector() || isRector(); }
}
