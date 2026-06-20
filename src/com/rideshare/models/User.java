package com.rideshare.models;

public abstract class User {
    protected String id;
    protected String name;
    protected int location; // simulated 1D location

    public User(String id, String name, int location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getLocation() {
        return location;
    }

    public void setLocation(int location) {
        this.location = location;
    }
}
