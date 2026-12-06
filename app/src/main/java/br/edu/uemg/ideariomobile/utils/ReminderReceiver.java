package br.edu.uemg.ideariomobile.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;

public class ReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_IDEA_ID = "extra_reminder_idea_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        long ideaId = intent.getLongExtra(EXTRA_IDEA_ID, -1L);
        if (ideaId <= 0) {
            return;
        }
        IdeaDao dao = new IdeaDao(context);
        IdeaModel idea = dao.findById(ideaId);
        if (idea != null) {
            NotificationHelper.sendReminder(context, idea);
        }
    }
}