package com.example.animstudiopmis;

import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.VH> {

    private ArrayList<Member> items = new ArrayList<>();
    private ItemActionListener<Member> listener;

    public void setListener(ItemActionListener<Member> listener) {
        this.listener = listener;
    }

    public void setData(ArrayList<Member> data) {
        items = data;
        notifyDataSetChanged();
    }

    public Member getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Member m = items.get(position);
        holder.txtName.setText(FontUtil.withDigits(m.getName()));
        holder.txtRole.setText(FontUtil.withDigits(m.getRole()));
        holder.txtProject.setText(FontUtil.withDigits(m.getProjectName() == null
                ? "Unassigned" : "Project: " + m.getProjectName()));

        holder.btnMore.setOnClickListener(v -> {
            if (listener != null) listener.onMoreClick(v, m);
        });

        holder.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
            menu.setHeaderTitle(m.getName());
            new MenuInflater(v.getContext()).inflate(R.menu.menu_context_item, menu);
            for (int i = 0; i < menu.size(); i++) {
                menu.getItem(i).setOnMenuItemClickListener(mi -> {
                    if (listener != null) listener.onContextAction(mi.getItemId(), m);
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
        TextView txtName, txtRole, txtProject;
        ImageButton btnMore;

        VH(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtRole = itemView.findViewById(R.id.txtRole);
            txtProject = itemView.findViewById(R.id.txtProject);
            btnMore = itemView.findViewById(R.id.btnMore);
        }
    }
}