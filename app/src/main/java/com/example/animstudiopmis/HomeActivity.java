package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        navView.setNavigationItemSelectedListener(this::onDrawerItemSelected);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        openWorkspace(R.id.cardProjects, 0);
        openWorkspace(R.id.cardTasks, 1);
        openWorkspace(R.id.cardTeam, 2);
        setupModule(R.id.cardSchedule, R.string.module_schedule);
        setupModule(R.id.cardReports, R.string.module_reports);
        setupModule(R.id.cardSettings, R.string.module_settings);
    }

    @Override
    protected void onResume() {
        super.onResume();
        navView.setCheckedItem(R.id.nav_dashboard);
        loadProjects();
    }

    // Fills the banner and the assigned project cards from the database
    private void loadProjects() {
        LinearLayout container = findViewById(R.id.projectsContainer);
        TextView txtNoProjects = findViewById(R.id.txtNoProjects);
        TextView txtBanner = findViewById(R.id.txtBanner);
        container.removeAllViews();

        ArrayList<Project> projects = DatabaseHelper.getInstance(this).getAllProjects();

        if (projects.isEmpty()) {
            txtNoProjects.setVisibility(View.VISIBLE);
            txtBanner.setText("No projects assigned yet");
            return;
        }
        txtNoProjects.setVisibility(View.GONE);

        Project first = projects.get(0);
        txtBanner.setText(FontUtil.withDigits("Due soon: " + first.getName()
                + " - " + first.getDeadline()));

        int max = Math.min(3, projects.size());
        for (int i = 0; i < max; i++) {
            Project p = projects.get(i);
            View card = getLayoutInflater().inflate(R.layout.item_project, container, false);

            ((TextView) card.findViewById(R.id.txtName)).setText(FontUtil.withDigits(p.getName()));
            ((TextView) card.findViewById(R.id.txtPercent)).setText(FontUtil.withDigits(p.getOverall() + "%"));
            ((TextView) card.findViewById(R.id.txtStage)).setText(
                    FontUtil.withDigits("Current stage: " + p.getCurrentStage()));
            ((TextView) card.findViewById(R.id.txtDeadline)).setText(
                    FontUtil.withDigits("Deadline: " + p.getDeadline()));
            ((LinearProgressIndicator) card.findViewById(R.id.progress)).setProgress(p.getOverall());
            card.findViewById(R.id.btnMore).setVisibility(View.GONE);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, ProjectDetailActivity.class);
                intent.putExtra("project_id", p.getId());
                startActivity(intent);
            });
            container.addView(card);
        }
    }

    private boolean onDrawerItemSelected(MenuItem item) {
        int id = item.getItemId();
        drawerLayout.closeDrawer(GravityCompat.START);

        if (id == R.id.nav_projects) {
            startWorkspace(0);
        } else if (id == R.id.nav_tasks) {
            startWorkspace(1);
        } else if (id == R.id.nav_team) {
            startWorkspace(2);
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
        } else if (id == R.id.nav_logout) {
            Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        }
        return true;
    }

    private void startWorkspace(int tab) {
        Intent intent = new Intent(this, WorkspaceActivity.class);
        intent.putExtra(WorkspaceActivity.EXTRA_TAB, tab);
        startActivity(intent);
    }

    private void setupModule(int cardId, int nameRes) {
        findViewById(cardId).setOnClickListener(v -> {
            String message = getString(R.string.msg_coming_soon, getString(nameRes));
            Toast.makeText(HomeActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void openWorkspace(int cardId, int tab) {
        findViewById(cardId).setOnClickListener(v -> startWorkspace(tab));
    }
}