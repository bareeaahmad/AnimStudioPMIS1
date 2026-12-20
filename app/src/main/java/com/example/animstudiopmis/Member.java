package com.example.animstudiopmis;

public class Member {
    private long id;
    private String name;
    private String role;
    private long projectId;
    private String projectName;

    public Member(long id, String name, String role, long projectId, String projectName) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.projectId = projectId;
        this.projectName = projectName;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
}