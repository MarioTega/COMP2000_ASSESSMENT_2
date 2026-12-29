package com.example.myapplication.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.example.myapplication.R;

import java.util.function.Consumer;

/** Pop-ups from the prototypes: tick/cross confirm, reason input, and exit message. */
public final class DialogHelper {

    private DialogHelper() {}

    /** Message with a green tick (onYes) and a red cross (just closes). */
    public static void showConfirm(Context context, String message, Runnable onYes) {
        View view = inflate(context);
        ((TextView) view.findViewById(R.id.dialogMessage)).setText(message);
        view.findViewById(R.id.exitButton).setVisibility(View.GONE);

        AlertDialog dialog = create(context, view, true);

        view.findViewById(R.id.yesButton).setOnClickListener(v -> {
            dialog.dismiss();
            if (onYes != null) onYes.run();
        });
        view.findViewById(R.id.noButton).setOnClickListener(v -> dialog.dismiss());

        show(context, dialog);
    }

    /** Confirm dialog with an optional reason text field. */
    public static void showReasonConfirm(
            Context context,
            String message,
            String hint,
            Consumer<String> onYes
    ) {
        View view = inflate(context);
        ((TextView) view.findViewById(R.id.dialogMessage)).setText(message);
        EditText reasonInput = view.findViewById(R.id.dialogReasonInput);
        reasonInput.setHint(hint);
        reasonInput.setVisibility(View.VISIBLE);
        view.findViewById(R.id.exitButton).setVisibility(View.GONE);

        AlertDialog dialog = create(context, view, true);

        view.findViewById(R.id.yesButton).setOnClickListener(v -> {
            String reason = reasonInput.getText().toString().trim();
            dialog.dismiss();
            if (onYes != null) onYes.accept(reason);
        });
        view.findViewById(R.id.noButton).setOnClickListener(v -> dialog.dismiss());

        show(context, dialog);
    }

    /** Result/feedback message with a single exit button. */
    public static void showMessage(Context context, String message, boolean success, Runnable onExit) {
        View view = inflate(context);
        ((TextView) view.findViewById(R.id.dialogMessage)).setText(message);
        view.findViewById(R.id.confirmRow).setVisibility(View.GONE);

        android.widget.ImageView icon = view.findViewById(R.id.dialogIcon);
        icon.setVisibility(View.VISIBLE);
        if (success) {
            icon.setImageResource(R.drawable.ic_check);
            icon.setImageTintList(android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(context, R.color.emp_green)));
            icon.setBackgroundResource(R.drawable.bg_circle_green_soft);
        } else {
            icon.setImageResource(R.drawable.ic_close);
            icon.setImageTintList(android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(context, R.color.emp_red)));
            icon.setBackgroundResource(R.drawable.bg_pill);
            icon.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(context, R.color.emp_red_soft)));
        }

        view.findViewById(R.id.exitButton).setVisibility(View.VISIBLE);

        AlertDialog dialog = create(context, view, false);

        view.findViewById(R.id.exitButton).setOnClickListener(v -> {
            dialog.dismiss();
            if (onExit != null) onExit.run();
        });

        show(context, dialog);
    }

    private static View inflate(Context context) {
        return LayoutInflater.from(context).inflate(R.layout.dialog_prompt, null);
    }

    private static AlertDialog create(Context context, View view, boolean cancelable) {
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(cancelable)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    private static void show(Context context, AlertDialog dialog) {
        dialog.show();

        if (dialog.getWindow() != null) {
            int width = (int) (context.getResources()
                    .getDisplayMetrics().widthPixels * 0.85f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }
}
