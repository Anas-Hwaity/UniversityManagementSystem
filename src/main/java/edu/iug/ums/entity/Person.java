package edu.iug.ums.entity;

import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String name;
    private String password;

    public Person(int id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public void setPassword(String password) { this.password = password; }
    public boolean matchesPassword(String password) { return this.password.equals(password); }

    @Override
    public String toString() { return id + " - " + name; }
}
