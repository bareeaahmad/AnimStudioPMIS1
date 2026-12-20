package com.example.animstudiopmis;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class ProjectDetailActivity extends AppCompatActivity {

    private long projectId;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        db = DatabaseHelper.getInstance(this);
        projectId = getIntent().getLongExtra("project_id", -1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnCompleteStage).setOnClickListener(v -> {
            Project p = db.getProject(projectId);
            if (p != null) {
                String stage = p.getCurrentStage();
                db.completeCurrentStage(projectId);
                loadProject();
                Toast.makeText(this, stage + " stage completed", Toast.LENGTH_SHORT).show();
            }
        });

        // Tap a stage (its bar or its percent) to set the progress
        bindStage(R.id.barScript, R.id.pctScript, "script", "Script");
        bindStage(R.id.barStoryboard, R.id.pctStoryboard, "storyboard", "Storyboard");
        bindStage(R.id.barAnimation, R.id.pctAnimation, "animation", "Animation");
        bindStage(R.id.barEditing, R.id.pctEditing, "editing", "Editing");

        loadProject();
    }

    private void bindStage(int barId, int pctId, String column, String label) {
        View.OnClickListener listener = v -> showStageDialog(column, label);
        findViewById(barId).setOnClickListener(listener);
        findViewById(pctId).setOnClickListener(listener);
    }

    private void showStageDialog(String column, String label) {
        final String[] options = {"0%", "25%", "50%", "75%", "100%"};
        final int[] values = {0, 25, 50, 75, 100};
        new MaterialAlertDialogBuilder(this)
                .setTitle(label + " progress")
                .setItems(options, (dialog, which) -> {
                    db.updateStage(projectId, column, values[which]);
                    loadProject();
                    Toast.makeText(this, label + " set to " + options[which],
                            Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void loadProject() {
        Project p = db.getProject(projectId);
        if (p == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.txtProjectName)).setText(p.getName());
        ((TextView) findViewById(R.id.txtProjectStage)).setText(FontUtil.withDigits(
                "Current stage: " + p.getCurrentStage() + "   |   Deadline: " + p.getDeadline()));

        setStage(R.id.barScript, R.id.pctScript, p.getScript());
        setStage(R.id.barStoryboard, R.id.pctStoryboard, p.getStoryboard());
        setStage(R.id.barAnimation, R.id.pctAnimation, p.getAnimation());
        setStage(R.id.barEditing, R.id.pctEditing, p.getEditing());

        ((TextView) findViewById(R.id.txtOverall)).setText(p.getOverall() + "%");

        Button btnComplete = findViewById(R.id.btnCompleteStage);
        boolean completed = p.getCurrentStage().equals("Completed");
        btnComplete.setEnabled(!completed);
        btnComplete.setAlpha(completed ? 0.5f : 1f);

        ArrayList<Member> members = db.getMembersForProject(p.getId());
        int[] slots = {R.id.txtMember1, R.id.txtMember2, R.id.txtMember3};
        for (int i = 0; i < slots.length; i++) {
            TextView slot = findViewById(slots[i]);
            if (i < members.size()) {
                Member m = members.get(i);
                slot.setText(FontUtil.withDigits(m.getName() + " - " + m.getRole()));
                slot.setVisibility(View.VISIBLE);
            } else if (i == 0) {
                slot.setText("No team assigned yet");
                slot.setVisibility(View.VISIBLE);
            } else {
                slot.setVisibility(View.GONE);
            }
        }
    }

    private void setStage(int barId, int pctId, int value) {
        LinearProgressIndicator bar = findViewById(barId);
        bar.setProgress(value);
        ((TextView) findViewById(pctId)).setText(value + "%");
    }
}