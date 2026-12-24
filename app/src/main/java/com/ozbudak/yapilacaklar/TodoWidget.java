package com.ozbudak.yapilacaklar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.widget.RemoteViews;

public class TodoWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { draw(c, m, ids); }

    static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, TodoWidget.class));
        if (ids.length == 0) return;
        draw(c, m, ids);
        m.notifyAppWidgetViewDataChanged(ids, R.id.list);
    }

    private static void draw(Context c, AppWidgetManager m, int[] ids) {
        int fixed = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        // Satirdaki kutucuk kendi numarasini ekler, bu yuzden sablon degistirilebilir olmali
        int template = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
        int count = Store.all(c).size();
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            Intent list = new Intent(c, TodoListService.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
            list.setData(Uri.parse(list.toUri(Intent.URI_INTENT_SCHEME)));
            v.setRemoteAdapter(R.id.list, list);
            v.setEmptyView(R.id.list, R.id.empty);
            v.setTextViewText(R.id.count, count == 0 ? "" : String.valueOf(count));
            v.setPendingIntentTemplate(R.id.list, PendingIntent.getBroadcast(c, 0, new Intent(c, DoneReceiver.class), template));
            v.setOnClickPendingIntent(R.id.add, PendingIntent.getActivity(c, 1, new Intent(c, AddActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), fixed));
            v.setOnClickPendingIntent(R.id.header, PendingIntent.getActivity(c, 2, new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), fixed));
            m.updateAppWidget(id, v);
        }
    }
}
