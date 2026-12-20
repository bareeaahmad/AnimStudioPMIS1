package com.example.animstudiopmis;

import android.view.View;

public interface ItemActionListener<T> {
    void onMoreClick(View anchor, T item);
    void onContextAction(int menuItemId, T item);

    // Optional: a plain tap on the card (only the Projects tab uses it)
    default void onItemClick(T item) {
    }
}