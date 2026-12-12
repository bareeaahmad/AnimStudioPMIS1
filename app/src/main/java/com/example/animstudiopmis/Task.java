package com.example.animstudiopmis;

public class Task {
    private long id;
    private String title;
    private long projectId;
    private String projectName;
    private boolean done;

    public Task(long id, String title, long projectId, String projectName, boolean done) {
        this.id = id;
        this.title = title;
        this.projectId = projectId;
        this.projectName = projectName;
        this.done = done;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public long getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public boolean isDone() { return done; }
}