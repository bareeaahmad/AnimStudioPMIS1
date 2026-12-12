package com.example.animstudiopmis;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {

    private ArrayList<Task> items = new ArrayList<>();
    private ItemActionListener<Task> listener;

    public void setListener(ItemActionListener<Task> listener) {
        this.listener = listener;
    }

    public void setData(ArrayList<Task> data) {
        items = data;
        notifyDataSetChanged();
    }

    public Task getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Task t = items.get(position);
        holder.txtTitle.setText(FontUtil.withDigits(t.getTitle()));
        holder.txtProject.setText(FontUtil.withDigits(
                t.getProjectName() == null ? "No project" : t.getProjectName()));

        int color = t.isDone() ? R.color.app_accent : R.color.app_hint;
        holder.imgStatus.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), color));

        if (t.isDone()) {
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.txtTitle.setPaintFlags(holder.txtTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        holder.btnMore.setOnClickListener(v -> {
            if (listener != null) listener.onMoreClick(v, t);
        });

        holder.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            menu.setHeaderTitle(t.getTitle());
            new MenuInflater(v.getContext()).inflate(R.menu.menu_context_item, menu);
            for (int i = 0; i < menu.size(); i++) {
                menu.getItem(i).setOnMenuItemClickListener(mi -> {
                    if (listener != null) listener.onContextAction(mi.getItemId(), t);
                    return true;
                });
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtTitle, txtProject;
        ImageView imgStatus;
        ImageButton btnMore;

        VH(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtProject = itemView.findViewById(R.id.txtProject);
            imgStatus = itemView.findViewById(R.id.imgStatus);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}