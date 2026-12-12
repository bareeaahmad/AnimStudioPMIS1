package com.example.animstudiopmis;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class WorkspacePagerAdapter extends FragmentStateAdapter {

    public WorkspacePagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return ItemsFragment.newInstance(position);
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}