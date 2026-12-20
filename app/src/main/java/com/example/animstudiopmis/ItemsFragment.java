package com.example.animstudiopmis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

public class ItemsFragment extends Fragment {

    public static final int TYPE_PROJECTS = 0;
    public static final int TYPE_TASKS = 1;
    public static final int TYPE_TEAM = 2;
    private static final String ARG_TYPE = "type";

    private int type;
    private RecyclerView recycler;
    private TextView txtEmpty;

    private ProjectAdapter projectAdapter;
    private TaskAdapter taskAdapter;
    private MemberAdapter memberAdapter;

    private String query = "";
    private boolean sortAz = false;

    public static ItemsFragment newInstance(int type) {
        ItemsFragment fragment = new ItemsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TYPE, type);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        type = requireArguments().getInt(ARG_TYPE, TYPE_PROJECTS);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_items, container, false);
        recycler = view.findViewById(R.id.recycler);
        txtEmpty = view.findViewById(R.id.txtEmpty);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (type == TYPE_PROJECTS) {
            projectAdapter = new ProjectAdapter();
            projectAdapter.setListener(new ItemActionListener<Project>() {

                @Override
                public void onItemClick(Project item) {
                    Intent intent = new Intent(requireContext(), ProjectDetailActivity.class);
                    intent.putExtra("project_id", item.getId());
                    startActivity(intent);
                }
                @Override
                public void onMoreClick(View anchor, Project item) {
                    showProjectPopup(anchor, item);
                }

                @Override
                public void onContextAction(int menuItemId, Project item) {
                    handleProjectContext(menuItemId, item);
                }
            });
            recycler.setAdapter(projectAdapter);

        } else if (type == TYPE_TASKS) {
            taskAdapter = new TaskAdapter();
            taskAdapter.setListener(new ItemActionListener<Task>() {
                @Override
                public void onMoreClick(View anchor, Task item) {
                    showTaskPopup(anchor, item);
                }

                @Override
                public void onContextAction(int menuItemId, Task item) {
                    handleTaskContext(menuItemId, item);
                }
            });
            recycler.setAdapter(taskAdapter);

        } else {
            memberAdapter = new MemberAdapter();
            memberAdapter.setListener(new ItemActionListener<Member>() {
                @Override
                public void onMoreClick(View anchor, Member item) {
                    showMemberPopup(anchor, item);
                }

                @Override
                public void onContextAction(int menuItemId, Member item) {
                    handleMemberContext(menuItemId, item);

                }
            });
            recycler.setAdapter(memberAdapter);
        }
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private DatabaseHelper db() {
        return DatabaseHelper.getInstance(requireContext());
    }

    // ---------- Called by the toolbar menu in WorkspaceActivity ----------
    public void setQuery(String q) {
        query = q == null ? "" : q.trim().toLowerCase();
        reload();
    }

    public void setSortAz(boolean az) {
        sortAz = az;
        reload();
    }

    public void reload() {
        if (isAdded() && recycler != null) {
            loadData();
        }
    }

    public void loadData() {
        int count;
        if (type == TYPE_PROJECTS) {
            ArrayList<Project> list = db().getAllProjects();
            if (!query.isEmpty()) {
                list.removeIf(p -> !p.getName().toLowerCase().contains(query));
            }
            if (sortAz) {
                Collections.sort(list, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            }
            projectAdapter.setData(list);
            count = list.size();

        } else if (type == TYPE_TASKS) {
            ArrayList<Task> list = db().getAllTasks();
            if (!query.isEmpty()) {
                list.removeIf(t -> !t.getTitle().toLowerCase().contains(query));
            }
            if (sortAz) {
                Collections.sort(list, (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
            }
            taskAdapter.setData(list);
            count = list.size();

        } else {
            ArrayList<Member> list = db().getAllMembers();
            if (!query.isEmpty()) {
                list.removeIf(m -> !m.getName().toLowerCase().contains(query));
            }
            if (sortAz) {
                Collections.sort(list, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            }
            memberAdapter.setData(list);
            count = list.size();
        }
        txtEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private void toast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    // ================= PROJECTS =================
    private void showProjectPopup(View anchor, Project p) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_project, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                DialogHelper.showInput(requireContext(), "Edit project",
                        "Project name", p.getName(), null, null,
                        (name, ignored) -> DialogHelper.pickDate(requireContext(),
                                p.getDeadlineIso(), iso -> {
                                    db().updateProject(p.getId(), name, iso);
                                    loadData();
                                    toast("Project updated");
                        }));
            } else if (item.getItemId() == R.id.action_complete_stage) {
                db().completeCurrentStage(p.getId());
                loadData();
                toast(p.getCurrentStage() + " stage completed");
            }
            return true;
        });
        popup.show();
    }

    private void handleProjectContext(int id, Project p) {
        if (id == R.id.action_details) {
            String message = "Current stage: " + p.getCurrentStage()
                    + "\nOverall progress: " + p.getOverall() + "%"
                    + "\nScript: " + p.getScript() + "%"
                    + "\nStoryboard: " + p.getStoryboard() + "%"
                    + "\nAnimation: " + p.getAnimation() + "%"
                    + "\nEditing: " + p.getEditing() + "%"
                    + "\nDeadline: " + p.getDeadline();
            DialogHelper.showInfo(requireContext(), p.getName(), message);
        } else if (id == R.id.action_delete) {
            DialogHelper.showConfirm(requireContext(), "Delete project",
                    "Delete " + p.getName() + " with its tasks and team?", () -> {
                        db().deleteProject(p.getId());
                        loadData();
                        toast("Project deleted");
                    });
        }
    }

    // ================= TASKS =================
    private void showTaskPopup(View anchor, Task t) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_task, popup.getMenu());
        popup.getMenu().findItem(R.id.action_toggle_done)
                .setTitle(t.isDone() ? "Mark as to do" : "Mark as done");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_toggle_done) {
                db().setTaskDone(t.getId(), !t.isDone());
                loadData();
            } else if (item.getItemId() == R.id.action_edit) {
                DialogHelper.showInput(requireContext(), "Edit task",
                        "Task title", t.getTitle(), null, null,
                        (title, ignored) -> {
                            db().updateTaskTitle(t.getId(), title);
                            loadData();
                            toast("Task updated");
                        });
            }
            return true;
        });
        popup.show();
    }

    private void handleTaskContext(int id, Task t) {
        if (id == R.id.action_details) {
            String message = "Project: " + (t.getProjectName() == null ? "None" : t.getProjectName())
                    + "\nStatus: " + (t.isDone() ? "Done" : "To do");
            DialogHelper.showInfo(requireContext(), t.getTitle(), message);
        } else if (id == R.id.action_delete) {
            DialogHelper.showConfirm(requireContext(), "Delete task",
                    "Delete this task?", () -> {
                        db().deleteTask(t.getId());
                        loadData();
                        toast("Task deleted");
                    });
        }
    }

    // ================= TEAM =================
    private void showMemberPopup(View anchor, Member m) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_popup_member, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                DialogHelper.showInput(requireContext(), "Edit team member",
                        "Name", m.getName(), "Role", m.getRole(),
                        (name, role) -> {
                            db().updateMember(m.getId(), name, role);
                            loadData();
                            toast("Member updated");
                        });
            }
            return true;
        });
        popup.show();
    }

    private void handleMemberContext(int id, Member m) {
        if (id == R.id.action_details) {
            String message = "Role: " + m.getRole()
                    + "\nProject: " + (m.getProjectName() == null ? "Unassigned" : m.getProjectName());
            DialogHelper.showInfo(requireContext(), m.getName(), message);
        } else if (id == R.id.action_delete) {
            DialogHelper.showConfirm(requireContext(), "Remove member",
                    "Remove " + m.getName() + " from the team?", () -> {
                        db().deleteMember(m.getId());
                        loadData();
                        toast("Member removed");
                    });
        }
    }
}