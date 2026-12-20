package com.example.animstudiopmis;

import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.VH> {

    private ArrayList<Project> items = new ArrayList<>();
    private ItemActionListener<Project> listener;

    public void setListener(ItemActionListener<Project> listener) {
        this.listener = listener;
    }

    public void setData(ArrayList<Project> data) {
        items = data;
        notifyDataSetChanged();
    }

    public Project getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_project, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Project p = items.get(position);
        holder.txtName.setText(FontUtil.withDigits(p.getName()));
        holder.txtPercent.setText(FontUtil.withDigits(p.getOverall() + "%"));
        holder.txtStage.setText(FontUtil.withDigits("Current stage: " + p.getCurrentStage()));
        holder.txtDeadline.setText(FontUtil.withDigits("Deadline: " + p.getDeadline()));
        holder.progress.setProgress(p.getOverall());

        holder.btnMore.setOnClickListener(v -> {
            if (listener != null) listener.onMoreClick(v, p);
        });

        holder.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            menu.setHeaderTitle(p.getName());
            new MenuInflater(v.getContext()).inflate(R.menu.menu_context_item, menu);
            for (int i = 0; i < menu.size(); i++) {
                menu.getItem(i).setOnMenuItemClickListener(mi -> {
                    if (listener != null) listener.onContextAction(mi.getItemId(), p);
                    return true;
                });
            }
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(p);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtName, txtPercent, txtStage, txtDeadline;
        LinearProgressIndicator progress;
        ImageButton btnMore;

        VH(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtPercent = itemView.findViewById(R.id.txtPercent);
            txtStage = itemView.findViewById(R.id.txtStage);
            txtDeadline = itemView.findViewById(R.id.txtDeadline);
            progress = itemView.findViewById(R.id.progress);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}