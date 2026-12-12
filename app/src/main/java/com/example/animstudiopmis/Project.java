package com.example.animstudiopmis;

public class Project {
    private long id;
    private String name;
    private int script, storyboard, animation, editing;
    private String deadline;

    public Project(long id, String name, int script, int storyboard,
                   int animation, int editing, String deadline) {
        this.id = id;
        this.name = name;
        this.script = script;
        this.storyboard = storyboard;
        this.animation = animation;
        this.editing = editing;
        this.deadline = deadline;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public int getScript() { return script; }
    public int getStoryboard() { return storyboard; }
    public int getAnimation() { return animation; }
    public int getEditing() { return editing; }
    public String getDeadline() { return deadline; }

    public void setName(String name) { this.name = name; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public int getOverall() {
        return (script + storyboard + animation + editing) / 4;
    }

    public String getCurrentStage() {
        if (script < 100) return "Script";
        if (storyboard < 100) return "Storyboard";
        if (animation < 100) return "Animation";
        if (editing < 100) return "Editing";
        return "Completed";
    }
}