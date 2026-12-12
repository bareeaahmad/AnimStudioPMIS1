package com.example.animstudiopmis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
            recycler.setAdapter(projectAdapter);
        } else if (type == TYPE_TASKS) {
            taskAdapter = new TaskAdapter();
            recycler.setAdapter(taskAdapter);
        } else {
            memberAdapter = new MemberAdapter();
            recycler.setAdapter(memberAdapter);
        }
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    public void loadData() {
        DatabaseHelper db = DatabaseHelper.getInstance(requireContext());
        int count;

        if (type == TYPE_PROJECTS) {
            projectAdapter.setData(db.getAllProjects());
            count = projectAdapter.getItemCount();
        } else if (type == TYPE_TASKS) {
            taskAdapter.setData(db.getAllTasks());
            count = taskAdapter.getItemCount();
        } else {
            memberAdapter.setData(db.getAllMembers());
            count = memberAdapter.getItemCount();
        }

        txtEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }
}