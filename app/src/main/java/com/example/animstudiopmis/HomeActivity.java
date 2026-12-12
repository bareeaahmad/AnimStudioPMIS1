package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Profile icon opens the Profile screen
        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        // Module cards: demo message for now
        openWorkspace(R.id.cardProjects, 0);
        openWorkspace(R.id.cardTasks, 1);
        openWorkspace(R.id.cardTeam, 2);
        setupModule(R.id.cardSchedule, R.string.module_schedule);
        setupModule(R.id.cardReports, R.string.module_reports);
        setupModule(R.id.cardSettings, R.string.module_settings);

        // Project cards open the detail screen
        setupProject(R.id.cardProject1, 0);
        setupProject(R.id.cardProject2, 1);
        setupProject(R.id.cardProject3, 2);
    }

    private void setupModule(int cardId, int nameRes) {
        findViewById(cardId).setOnClickListener(v -> {
            String message = getString(R.string.msg_coming_soon, getString(nameRes));
            Toast.makeText(HomeActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
    private void openWorkspace(int cardId, int tab) {
        findViewById(cardId).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, WorkspaceActivity.class);
            intent.putExtra(WorkspaceActivity.EXTRA_TAB, tab);
            startActivity(intent);
        });
    }
    private void setupProject(int cardId, int projectIndex) {
        findViewById(cardId).setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, ProjectDetailActivity.class);
            intent.putExtra("project_index", projectIndex);
            startActivity(intent);
        });
    }
}