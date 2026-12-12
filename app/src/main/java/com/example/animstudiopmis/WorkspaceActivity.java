package com.example.animstudiopmis;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class WorkspaceActivity extends AppCompatActivity {

    public static final String EXTRA_TAB = "tab";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workspace);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.ws_title);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager.setAdapter(new WorkspacePagerAdapter(this));

        final int[] titles = {R.string.module_projects, R.string.module_tasks, R.string.module_team};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(titles[position])).attach();

        viewPager.setCurrentItem(getIntent().getIntExtra(EXTRA_TAB, 0), false);

        findViewById(R.id.fabAdd).setOnClickListener(v ->
                Toast.makeText(this, "Add (coming next)", Toast.LENGTH_SHORT).show());
    }
}