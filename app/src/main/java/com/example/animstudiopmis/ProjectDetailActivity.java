package com.example.animstudiopmis;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class ProjectDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        long projectId = getIntent().getLongExtra("project_id", -1);
        DatabaseHelper db = DatabaseHelper.getInstance(this);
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

        // Team members of this project (first three shown)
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