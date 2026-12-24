package com.ozbudak.yapilacaklar;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;

import java.util.ArrayList;
import java.util.List;

public class TodoListService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) { return new Rows(getApplicationContext()); }

    static final class Rows implements RemoteViewsFactory {
        private final Context c;
        private List<Store.Item> items = new ArrayList<>();

        Rows(Context c) { this.c = c; }

        @Override public void onCreate() { }
        @Override public void onDataSetChanged() { items = Store.all(c); }
        @Override public void onDestroy() { }
        @Override public int getCount() { return items.size(); }

        @Override
        public RemoteViews getViewAt(int position) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_row);
            if (position < 0 || position >= items.size()) return v;
            Store.Item item = items.get(position);
            v.setTextViewText(R.id.text, item.text);
            v.setContentDescription(R.id.box, c.getString(R.string.done, item.text));
            v.setOnClickFillInIntent(R.id.box, new Intent().putExtra(DoneReceiver.ID, item.id));
            return v;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position < items.size() ? items.get(position).id : -1; }
        @Override public boolean hasStableIds() { return true; }
    }
}
