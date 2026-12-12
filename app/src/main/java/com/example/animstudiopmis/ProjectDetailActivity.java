package com.example.animstudiopmis;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;

public class ProjectDetailActivity extends AppCompatActivity {

    // Demo data: one entry per project (same order as the Home cards)
    private final int[] names = {R.string.proj1_name, R.string.proj2_name, R.string.proj3_name};
    private final int[] stages = {R.string.proj1_stage, R.string.proj2_stage, R.string.proj3_stage};

    // Progress per stage: Script, Storyboard, Animation, Editing
    private final int[][] progress = {
            {100, 100, 45, 15},
            {100, 55, 5, 0},
            {100, 100, 100, 40}
    };

    private final String[][] team = {
            {"Sara Khan - Lead Animator", "Omar Ali - Storyboard Artist", "Hina Raza - Sound Editor"},
            {"Bilal Ahmed - Director", "Maryam Noor - Storyboard Artist", "Zain Malik - Background Artist"},
            {"Ayesha Tariq - Editor", "Usman Shah - Compositor", "Fatima Iqbal - Colorist"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_detail);

        // Read the note that Home put on the Intent
        int index = getIntent().getIntExtra("project_index", 0);
        if (index < 0 || index >= names.length) {
            index = 0;
        }

        ((TextView) findViewById(R.id.txtProjectName)).setText(names[index]);
        ((TextView) findViewById(R.id.txtProjectStage)).setText(stages[index]);

        int[] p = progress[index];
        setStage(R.id.barScript, R.id.pctScript, p[0]);
        setStage(R.id.barStoryboard, R.id.pctStoryboard, p[1]);
        setStage(R.id.barAnimation, R.id.pctAnimation, p[2]);
        setStage(R.id.barEditing, R.id.pctEditing, p[3]);

        // Overall = average of the 4 stages
        int overall = (p[0] + p[1] + p[2] + p[3]) / 4;
        ((TextView) findViewById(R.id.txtOverall)).setText(overall + "%");

        ((TextView) findViewById(R.id.txtMember1)).setText(team[index][0]);
        ((TextView) findViewById(R.id.txtMember2)).setText(team[index][1]);
        ((TextView) findViewById(R.id.txtMember3)).setText(team[index][2]);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setStage(int barId, int pctId, int value) {
        LinearProgressIndicator bar = findViewById(barId);
        bar.setProgress(value);
        ((TextView) findViewById(pctId)).setText(value + "%");
    }
}