package com.example.studyflow;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class TaskReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TASK_NAME = "taskName";

    @Override
    public void onReceive(Context context, Intent intent) {
        String taskName = intent.getStringExtra(EXTRA_TASK_NAME);
        if (taskName == null || taskName.isEmpty()) {
            return;
        }
        NotificationHelper.createChannel(context);
        NotificationHelper.showReminder(context, taskName);
    }
}
