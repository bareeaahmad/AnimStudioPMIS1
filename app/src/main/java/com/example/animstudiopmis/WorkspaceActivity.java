package com.example.animstudiopmis;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;

public class WorkspaceActivity extends AppCompatActivity {

    public static final String EXTRA_TAB = "tab";

    private ViewPager2 viewPager;
    private boolean sortAz = false;

    private interface ProjectChosen {
        void onChosen(long projectId);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workspace);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.ws_title);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        viewPager = findViewById(R.id.viewPager);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        viewPager.setAdapter(new WorkspacePagerAdapter(this));

        final int[] titles = {R.string.module_projects, R.string.module_tasks, R.string.module_team};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> tab.setText(titles[position])).attach();

        viewPager.setCurrentItem(getIntent().getIntExtra(EXTRA_TAB, 0), false);

        findViewById(R.id.fabAdd).setOnClickListener(v -> addItem());
    }

    // ================= OPTIONS MENU =================
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_workspace, menu);

        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();
        searchView.setQueryHint(getString(R.string.menu_search));
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                applyQuery(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                applyQuery(newText);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_sort) {
            sortAz = !sortAz;
            item.setTitle(sortAz ? "Original order" : getString(R.string.menu_sort));
            for (ItemsFragment f : getFragments()) {
                f.setSortAz(sortAz);
            }
            Toast.makeText(this, sortAz ? "Sorted A-Z" : "Original order", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.action_reminders) {
            if (!ReminderHelper.canNotify(this)) {
                Toast.makeText(this, "Please allow notifications for this app in phone settings",
                        Toast.LENGTH_LONG).show();
            } else {
                int sent = ReminderHelper.checkDeadlines(this);
                Toast.makeText(this, sent + " reminder(s) sent", Toast.LENGTH_SHORT).show();
            }
            return true;

        } else if (id == R.id.action_about) {
            DialogHelper.showInfo(this, "ANIMORA STUDIO",
                    "Project Management Information System for an animation studio.\n\n"
                            + "Data is stored locally in a SQLite database.");
            return true;

        } else if (id == R.id.action_logout) {
            Toast.makeText(this, R.string.msg_logged_out, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private ArrayList<ItemsFragment> getFragments() {
        ArrayList<ItemsFragment> list = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Fragment f = getSupportFragmentManager().findFragmentByTag("f" + i);
            if (f instanceof ItemsFragment) {
                list.add((ItemsFragment) f);
            }
        }
        return list;
    }

    private void applyQuery(String query) {
        for (ItemsFragment f : getFragments()) {
            f.setQuery(query);
        }
    }

    private void reloadAll() {
        for (ItemsFragment f : getFragments()) {
            f.reload();
        }
    }

    // ================= ADD BUTTON (+) =================
    private void addItem() {
        int tab = viewPager.getCurrentItem();
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        if (tab == ItemsFragment.TYPE_PROJECTS) {
            DialogHelper.showInput(this, "New project",
                    "Project name", null, null, null,
                    (name, ignored) -> DialogHelper.pickDate(this, DateUtil.todayPlus(14), iso -> {
                        db.insertProject(name, iso);
                        reloadAll();
                        Toast.makeText(this, "Project added", Toast.LENGTH_SHORT).show();
                    }));

        } else if (tab == ItemsFragment.TYPE_TASKS) {
            DialogHelper.showInput(this, "New task",
                    "Task title", null, null, null,
                    (title, ignored) -> chooseProject(projectId -> {
                        db.insertTask(title, projectId);
                        reloadAll();
                        Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
                    }));

        } else {
            DialogHelper.showInput(this, "New team member",
                    "Name", null, "Role", null,
                    (name, role) -> chooseProject(projectId -> {
                        db.insertMember(name, role.isEmpty() ? "Team member" : role, projectId);
                        reloadAll();
                        Toast.makeText(this, "Member added", Toast.LENGTH_SHORT).show();
                    }));
        }
    }

    private void chooseProject(ProjectChosen callback) {
        ArrayList<Project> projects = DatabaseHelper.getInstance(this).getAllProjects();
        if (projects.isEmpty()) {
            callback.onChosen(0);
            return;
        }
        String[] names = new String[projects.size()];
        for (int i = 0; i < projects.size(); i++) {
            names[i] = projects.get(i).getName();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Assign to project")
                .setItems(names, (dialog, which) -> callback.onChosen(projects.get(which).getId()))
                .show();
    }
}