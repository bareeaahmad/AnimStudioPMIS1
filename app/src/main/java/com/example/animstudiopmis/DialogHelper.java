package com.example.animstudiopmis;

import android.content.Context;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DialogHelper {

    public interface InputCallback {
        void onSave(String first, String second);
    }

    // A pop-up form with one or two text boxes. Pass hint2 = null for a single box.
    public static void showInput(Context context, String title,
                                 String hint1, String value1,
                                 String hint2, String value2,
                                 InputCallback callback) {
        int pad = (int) (20 * context.getResources().getDisplayMetrics().density);

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad / 2, pad, 0);

        EditText et1 = new EditText(context);
        et1.setHint(hint1);
        et1.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        if (value1 != null) et1.setText(value1);
        layout.addView(et1);

        EditText et2 = null;
        if (hint2 != null) {
            et2 = new EditText(context);
            et2.setHint(hint2);
            et2.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            if (value2 != null) et2.setText(value2);
            layout.addView(et2);
        }

        final EditText second = et2;
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String first = et1.getText().toString().trim();
            if (first.isEmpty()) {
                et1.setError(context.getString(R.string.err_required));
                return;
            }
            String secondText = second == null ? "" : second.getText().toString().trim();
            callback.onSave(first, secondText);
            dialog.dismiss();
        });
    }

    public static void showConfirm(Context context, String title, String message, Runnable onYes) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> onYes.run())
                .show();
    }

    public static void showInfo(Context context, String title, String message) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}