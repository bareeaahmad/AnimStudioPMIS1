package com.example.animstudiopmis;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "animora.db";
    private static final int DB_VERSION = 2;
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE projects (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, script INTEGER, storyboard INTEGER, "
                + "animation INTEGER, editing INTEGER, deadline TEXT)");
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, project_id INTEGER, done INTEGER DEFAULT 0)");
        db.execSQL("CREATE TABLE members (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, role TEXT, project_id INTEGER)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS projects");
        db.execSQL("DROP TABLE IF EXISTS tasks");
        db.execSQL("DROP TABLE IF EXISTS members");
        onCreate(db);
    }

    // ---------- Starter data (runs only the first time) ----------
    private void seed(SQLiteDatabase db) {
        long p1 = addProject(db, "Moonlight Express", 100, 100, 45, 15, DateUtil.todayPlus(2));
        long p2 = addProject(db, "Little Dino Diaries", 100, 55, 5, 0, DateUtil.todayPlus(14));
        long p3 = addProject(db, "Neon Samurai Pilot", 100, 100, 100, 40, DateUtil.todayPlus(1));
        long p4 = addProject(db, "Cloud Kingdom Short", 60, 0, 0, 0, DateUtil.todayPlus(45));

        addTask(db, "Animate train arrival scene", p1, 0);
        addTask(db, "Record voice-over lines", p1, 1);
        addTask(db, "Finish storyboard panels 12-20", p2, 0);
        addTask(db, "Final colour correction", p3, 0);
        addTask(db, "Approve character designs", p4, 1);
        addTask(db, "Write episode 2 script", p4, 0);

        addMember(db, "Sara Khan", "Lead Animator", p1);
        addMember(db, "Omar Ali", "Storyboard Artist", p1);
        addMember(db, "Hina Raza", "Sound Editor", p1);
        addMember(db, "Bilal Ahmed", "Director", p2);
        addMember(db, "Maryam Noor", "Storyboard Artist", p2);
        addMember(db, "Zain Malik", "Background Artist", p2);
        addMember(db, "Ayesha Tariq", "Editor", p3);
        addMember(db, "Usman Shah", "Compositor", p3);
        addMember(db, "Fatima Iqbal", "Colorist", p3);
        addMember(db, "Daniyal Hussain", "Scriptwriter", p4);
    }

    private long addProject(SQLiteDatabase db, String name, int s, int sb,
                            int a, int e, String deadline) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("script", s);
        v.put("storyboard", sb);
        v.put("animation", a);
        v.put("editing", e);
        v.put("deadline", deadline);
        return db.insert("projects", null, v);
    }

    private void addTask(SQLiteDatabase db, String title, long projectId, int done) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("project_id", projectId);
        v.put("done", done);
        db.insert("tasks", null, v);
    }

    private void addMember(SQLiteDatabase db, String name, String role, long projectId) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("role", role);
        v.put("project_id", projectId);
        db.insert("members", null, v);
    }

    // ---------- Projects ----------
    public ArrayList<Project> getAllProjects() {
        ArrayList<Project> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT * FROM projects ORDER BY id", null);
        while (c.moveToNext()) {
            list.add(readProject(c));
        }
        c.close();
        return list;
    }

    public Project getProject(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM projects WHERE id = ?", new String[]{String.valueOf(id)});
        Project p = null;
        if (c.moveToFirst()) {
            p = readProject(c);
        }
        c.close();
        return p;
    }

    private Project readProject(Cursor c) {
        return new Project(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getInt(c.getColumnIndexOrThrow("script")),
                c.getInt(c.getColumnIndexOrThrow("storyboard")),
                c.getInt(c.getColumnIndexOrThrow("animation")),
                c.getInt(c.getColumnIndexOrThrow("editing")),
                c.getString(c.getColumnIndexOrThrow("deadline")));
    }

    public long insertProject(String name, String deadline) {
        return addProject(getWritableDatabase(), name, 0, 0, 0, 0, deadline);
    }

    public void updateProject(long id, String name, String deadline) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("deadline", deadline);
        getWritableDatabase().update("projects", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteProject(long id) {
        SQLiteDatabase db = getWritableDatabase();
        String[] arg = {String.valueOf(id)};
        db.delete("tasks", "project_id = ?", arg);
        db.delete("members", "project_id = ?", arg);
        db.delete("projects", "id = ?", arg);
    }

    // ---------- Tasks ----------
    public ArrayList<Task> getAllTasks() {
        ArrayList<Task> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT t.id, t.title, t.project_id, t.done, p.name AS pname "
                        + "FROM tasks t LEFT JOIN projects p ON p.id = t.project_id "
                        + "ORDER BY t.done, t.id", null);
        while (c.moveToNext()) {
            list.add(new Task(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getLong(c.getColumnIndexOrThrow("project_id")),
                    c.getString(c.getColumnIndexOrThrow("pname")),
                    c.getInt(c.getColumnIndexOrThrow("done")) == 1));
        }
        c.close();
        return list;
    }

    public long insertTask(String title, long projectId) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("project_id", projectId);
        v.put("done", 0);
        return getWritableDatabase().insert("tasks", null, v);
    }

    public void setTaskDone(long id, boolean done) {
        ContentValues v = new ContentValues();
        v.put("done", done ? 1 : 0);
        getWritableDatabase().update("tasks", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateTaskTitle(long id, String title) {
        ContentValues v = new ContentValues();
        v.put("title", title);
        getWritableDatabase().update("tasks", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(long id) {
        getWritableDatabase().delete("tasks", "id = ?", new String[]{String.valueOf(id)});
    }

    // ---------- Team members ----------
    public ArrayList<Member> getAllMembers() {
        return queryMembers(null);
    }

    public ArrayList<Member> getMembersForProject(long projectId) {
        return queryMembers(String.valueOf(projectId));
    }

    private ArrayList<Member> queryMembers(String projectId) {
        ArrayList<Member> list = new ArrayList<>();
        String sql = "SELECT m.id, m.name, m.role, m.project_id, p.name AS pname "
                + "FROM members m LEFT JOIN projects p ON p.id = m.project_id "
                + (projectId == null ? "" : "WHERE m.project_id = ? ")
                + "ORDER BY m.id";
        Cursor c = getReadableDatabase().rawQuery(sql,
                projectId == null ? null : new String[]{projectId});
        while (c.moveToNext()) {
            list.add(new Member(
                    c.getLong(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("name")),
                    c.getString(c.getColumnIndexOrThrow("role")),
                    c.getLong(c.getColumnIndexOrThrow("project_id")),
                    c.getString(c.getColumnIndexOrThrow("pname"))));
        }
        c.close();
        return list;
    }

    public long insertMember(String name, String role, long projectId) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("role", role);
        v.put("project_id", projectId);
        return getWritableDatabase().insert("members", null, v);
    }

    public void deleteMember(long id) {
        getWritableDatabase().delete("members", "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateMember(long id, String name, String role) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("role", role);
        getWritableDatabase().update("members", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void completeCurrentStage(long id) {
        Project p = getProject(id);
        if (p == null) return;
        String column = null;
        if (p.getScript() < 100) column = "script";
        else if (p.getStoryboard() < 100) column = "storyboard";
        else if (p.getAnimation() < 100) column = "animation";
        else if (p.getEditing() < 100) column = "editing";
        if (column == null) return;

        ContentValues v = new ContentValues();
        v.put(column, 100);
        getWritableDatabase().update("projects", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void updateStage(long id, String column, int value) {
        if (!column.equals("script") && !column.equals("storyboard")
                && !column.equals("animation") && !column.equals("editing")) {
            return;
        }
        ContentValues v = new ContentValues();
        v.put(column, value);
        getWritableDatabase().update("projects", v, "id = ?", new String[]{String.valueOf(id)});
    }
}