package com.example.animstudiopmis;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class ReminderHelper {

    public static final String CHANNEL_ID = "deadline_reminders";
    private static final int DAYS_BEFORE = 3;

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Deadline reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminders for projects close to their deadline");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(context,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    // Sends a reminder for every unfinished project due within 3 days (or overdue).
    // Returns how many reminders were sent.
    @SuppressLint("MissingPermission")
    public static int checkDeadlines(Context context) {
        if (!canNotify(context)) {
            return 0;
        }
        createChannel(context);

        ArrayList<Project> projects = DatabaseHelper.getInstance(context).getAllProjects();
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        int sent = 0;

        for (Project p : projects) {
            int notificationId = (int) p.getId();
            int days = p.getDaysLeft();
            boolean finished = p.getCurrentStage().equals("Completed");

            // Remove old reminders for finished or not-yet-due projects
            if (finished || days > DAYS_BEFORE) {
                manager.cancel(notificationId);
                continue;
            }

            Intent intent = new Intent(context, ProjectDetailActivity.class);
            intent.putExtra("project_id", p.getId());
            PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            String when = DateUtil.relative(days);
            when = Character.toUpperCase(when.charAt(0)) + when.substring(1);
            String title = (days < 0 ? "Overdue: " : "Deadline approaching: ") + p.getName();
            String text = when + " - current stage: " + p.getCurrentStage()
                    + " (" + p.getOverall() + "% done)";

            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setColor(ContextCompat.getColor(context, R.color.app_primary))
                    .setContentTitle(title)
                    .setContentText(text)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setOnlyAlertOnce(true)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);

            manager.notify(notificationId, builder.build());
            sent++;
        }
        return sent;
    }
}