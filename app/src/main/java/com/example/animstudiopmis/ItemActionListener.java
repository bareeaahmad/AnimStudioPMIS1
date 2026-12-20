package com.example.animstudiopmis;

import android.view.View;

public interface ItemActionListener<T> {
    void onMoreClick(View anchor, T item);
    void onContextAction(int menuItemId, T item);
}